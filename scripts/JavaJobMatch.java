import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

class JavaJobMatch {
    private static final String HEADER = "公司\t岗位\t要求";
    private static final String USAGE = """
        java -Dfile.encoding=UTF-8 scripts/JavaJobMatch.java demo [示例目录]
        java -Dfile.encoding=UTF-8 scripts/JavaJobMatch.java match <简历.txt> <岗位.tsv>
        """;

    record Job(String company, String title, List<String> requirements) {}
    record Evidence(String requirement, String resumeLine) {}
    record Match(Job job, List<Evidence> evidence, List<String> gaps) {
        double coverage() {
            return (double) evidence.size() / job.requirements().size();
        }
    }

    public static void main(String[] args) {
        try {
            if (args.length == 0 || (args.length == 1 && args[0].equals("--help"))) {
                System.out.print(USAGE);
            } else if (args[0].equals("demo") && args.length <= 2) {
                Path examples = Path.of(args.length == 2 ? args[1] : "examples");
                report(examples.resolve("resume.txt"), examples.resolve("jobs.tsv"));
            } else if (args[0].equals("match") && args.length == 3) {
                report(Path.of(args[1]), Path.of(args[2]));
            } else {
                throw new IllegalArgumentException("命令或参数有误。\n" + USAGE);
            }
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("无法生成匹配报告。 " + e.getMessage());
            System.exit(2);
        }
    }

    private static List<Job> readJobs(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        if (lines.isEmpty() || !lines.get(0).replaceFirst("^\uFEFF", "").equals(HEADER)) {
            throw new IllegalArgumentException("岗位 TSV 首行应为「公司」「岗位」「要求」，用 Tab 分隔。");
        }
        List<Job> jobs = new ArrayList<>();
        for (int index = 1; index < lines.size(); index++) {
            String line = lines.get(index);
            if (line.isBlank()) {
                continue;
            }
            String[] columns = line.split("\t", -1);
            if (columns.length != 3 || columns[0].isBlank() || columns[1].isBlank()) {
                throw new IllegalArgumentException("岗位 TSV 第 " + (index + 1) + " 行应有三列且公司、岗位均有值。");
            }
            List<String> requirements = Pattern.compile("[,，、]").splitAsStream(columns[2])
                .map(String::strip).filter(term -> !term.isEmpty()).distinct().toList();
            if (requirements.isEmpty()) {
                throw new IllegalArgumentException("岗位 TSV 第 " + (index + 1) + " 行缺少要求。");
            }
            jobs.add(new Job(columns[0].strip(), columns[1].strip(), requirements));
        }
        if (jobs.isEmpty()) {
            throw new IllegalArgumentException("岗位 TSV 至少需要一条岗位。");
        }
        return jobs;
    }

    private static Match match(Job job, List<String> resumeLines) {
        List<Evidence> evidence = new ArrayList<>();
        List<String> gaps = new ArrayList<>();
        for (String requirement : job.requirements()) {
            String term = Pattern.quote(requirement);
            if (requirement.matches(".*[a-zA-Z0-9].*")) {
                term = "(?<![a-zA-Z0-9_])" + term + "(?![a-zA-Z0-9_])";
            }
            Pattern pattern = Pattern.compile(term, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
            resumeLines.stream().filter(line -> pattern.matcher(line).find()).findFirst()
                .ifPresentOrElse(line -> evidence.add(new Evidence(requirement, line.strip())),
                    () -> gaps.add(requirement));
        }
        return new Match(job, evidence, gaps);
    }

    private static void report(Path resume, Path jobs) throws IOException {
        List<String> resumeLines = Files.readAllLines(resume, StandardCharsets.UTF_8);
        if (resumeLines.stream().allMatch(String::isBlank)) {
            throw new IllegalArgumentException("简历为空，请提供 UTF-8 文本。");
        }
        List<Match> matches = readJobs(jobs).stream().map(job -> match(job, resumeLines))
            .sorted(Comparator.comparingDouble(Match::coverage).reversed()).toList();
        System.out.println("岗位匹配报告");
        System.out.println("按关键词覆盖排序，命中行需结合上下文核对。");
        for (Match result : matches) {
            System.out.printf(Locale.ROOT, "%n%s · %s · %d/%d 项有文本线索%n",
                result.job().company(), result.job().title(),
                result.evidence().size(), result.job().requirements().size());
            for (Evidence hit : result.evidence()) {
                System.out.printf("  %s → %s%n", hit.requirement(), hit.resumeLine());
            }
            if (!result.gaps().isEmpty()) {
                System.out.println("  待核实  " + String.join("、", result.gaps()));
            }
        }
    }
}
