package cn.zhangchao.tools.data

data class UpdateLog(
    val title: String,
    val content: String,
    val updateDate: String
)

val UpdateLogList: List<UpdateLog> = listOf(
    UpdateLog(
        title = "工具箱1.1.5更新内容",
        content = "修复一些已知的问题",
        updateDate = "2026-12-30"
    ),
    UpdateLog(
        title = "工具箱1.1.4更新内容",
        content = "优化微件显示内容",
        updateDate = "2026-12-26"
    ),
    UpdateLog(
        title = "工具箱1.1.3更新内容",
        content = "添加微件",
        updateDate = "2026-12-5"
    ),
    UpdateLog(
        title = "工具箱1.1.2更新内容",
        content = "添加删除数据找回功能",
        updateDate = "2026-1-13"
    ),
    UpdateLog(
        title = "工具箱1.1.1更新内容",
        content = "待办事项功能问题修复，修复保存待办日志后UI状态未重置的问题，修复UI状态在ViewModel中存在的权限和访问控制问题",
        updateDate = "2026-1-9"
    ),
    UpdateLog(
        title = "工具箱1.1.0更新内容",
        content = "推出待办事项功能，支持一键删除所有状态为【已办】的待办事项！",
        updateDate = "2026-1-8"
    ),
    UpdateLog(
        title = "工具箱1.0.0正式版发布",
        content = "集汉字大小写转换、吃药提醒、尿酸血压值记录、笔记功能于一身的工具箱App，正式版发布！",
        updateDate = "2026-1-3"
    )
)