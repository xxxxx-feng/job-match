# job-match · WorkBuddy 求职助手

石头试AI第 006 期用到的求职 Skill。它能在 WorkBuddy 里按求职条件筛岗、核对简历原句，并起草 HR 消息。

**[直接下载 job-match.zip](https://github.com/xxxxx-feng/job-match/releases/latest/download/job-match.zip)**

下载后把 ZIP 原样上传到 WorkBuddy。请在电脑上安装，实际发送和投递前由你亲自核对。

## 安装与试跑

在 WorkBuddy 桌面端打开「专家·技能·连接器 → 技能 → 添加技能 → 上传技能」，点击「选择 ZIP 文件」，选中 job-match.zip，按提示导入。在「已安装」中确认技能已启用。新建任务，输入 / 后选择 job-match，再粘贴下方任意一句。也可以在对话里直接点名技能。

> 请用 job-match 的内置样例演示，告诉我先投哪家，并写一句发给 HR 的话。

> 用 job-match 看我附的简历和两份招聘截图。北京 Java 后端，月薪下限 25K，双休，排除外包。按简历原句解释先投哪家，写一句招呼语，发之前让我核对。

> 用 job-match 在 BOSS 直聘找北京 Java 后端岗，月薪下限 25K，双休，排除外包。给我可打开的职位链接，条件没写的单独列。只做预览。

可使用当前会话模型，选择 DeepSeek 时以模型菜单显示的额度和费率为准。搜索需要可用的网页工具。遇到登录、验证或页面受限，可自行打开职位页，复制岗位正文或附截图。投递由本人核对后完成。内置样例均为虚构。

## 可选的本地关键词统计

只在需要离线统计时使用 JDK 17 或以上。解压后进入 job-match 文件夹执行以下命令。

```bash
java -Dfile.encoding=UTF-8 scripts/JavaJobMatch.java demo
java -Dfile.encoding=UTF-8 scripts/JavaJobMatch.java match "/path/to/resume.txt" "/path/to/jobs.tsv"
```

简历使用 UTF-8 纯文本。岗位文件参照 examples/jobs.tsv，保留首行，公司、岗位、要求用制表符分列，技术要求用逗号或顿号分隔。程序仅统计技术关键词，筛选待遇和起草招呼语在 WorkBuddy 对话里完成。
