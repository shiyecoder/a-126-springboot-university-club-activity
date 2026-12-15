# 基于SpringBoot+Vue的广科大社团活动管理系统设计与实现

**项目编号** `A-126`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-126，基于SpringBoot+Vue的广科大社团活动管理系统设计与实现」。具体材料以回复为准。

## 项目简介

设计并实现一套基于Vue框架的广科大社团活动管理系统，解决学校社团活动管理流程繁琐、各环节协同不足、数据分散割裂、参与情况统计低效、决策支撑不足等问题。实现社团活动"发起-审批-报名-执行-分析-优化"的闭环管理。

为管理员提供活动、用户、Club、注册、Announcement、菜单等后台管理能力，保证基础数据可维护、业务记录可追溯。

#### 适用角色

- **系统管理员**　系统最高权限，管理所有数据和用户，配置系统参数。
- **社团管理中心老师**　审批社团活动申请，监督社团运营，查看数据分析。
- **社团负责人**　管理本社团信息，发起活动申请，管理社团成员和活动报名。
- **学生**　浏览社团和活动信息，报名参加活动，签到，查看个人参与记录。
- **角色列表展示（分页）**　角色名称、角色编码、描述、创建时间。
- 为角色分配菜单权限（树形菜单勾选）。
- 修改密码（旧密码验证 + 新密码 + 确认密码）。

#### 核心功能

基于Vue的广科大社团活动管理系统设计与实现。

表单验证（必填项、格式校验、密码一致性）。

**用户管理（管理员）**

- **用户列表展示（分页）**　用户名、姓名、角色、手机号、状态、创建时间。
- **搜索条件**　用户名、姓名、角色（下拉框）、状态。

**菜单管理（管理员）**

- **菜单树形列表展示**　菜单名称、路径、图标、排序、类型（目录/菜单）。
- 菜单根据角色权限动态获取。
- **注意**　在菜单管理和分配菜单中隐藏"菜单管理"选项。

- **操作日志列表（分页）**　操作人、操作类型、操作内容、IP地址、操作时间。

**社团信息管理（管理员、社团管理中心老师）**

- **社团列表（分页）**　社团名称、社团类型、负责人、指导老师、成员数、成立时间、状态。
- **搜索条件**　社团名称、社团类型（下拉框：学术类/文体类/公益类/科技类/其他）、状态（下拉框）。
- **新增社团**　名称、类型、负责人（下拉选择）、指导老师、简介、社团logo（图片上传）、成立时间。

- **成员列表（分页）**　姓名、学号、年级、专业、角色（社长/副社长/部长/普通成员）、加入时间。

- **学生列表（分页）**　学号、姓名、性别、年级、专业、手机号、状态。

**活动申请（社团负责人）**

- **我的活动申请列表（分页）**　活动名称、类型、时间、地点、状态、创建时间。
- **搜索条件**　活动名称、状态（下拉框：草稿/待审批/已通过/已驳回）。

**活动审批（社团管理中心老师）**

- **待审批列表（分页）**　活动名称、申请社团、负责人、申请时间、状态。
- **搜索条件**　活动名称、社团名称、状态（下拉框）。

**活动管理（管理员、社团管理中心老师）**

- **所有活动列表（分页）**　活动名称、所属社团、类型、时间、地点、人数上限、报名人数、状态。
- **搜索条件**　活动名称、社团（下拉框）、类型（下拉框）、状态（下拉框）、时间范围。

**报名管理**

- **可报名活动列表（分页）**　活动名称、社团、时间、地点、剩余名额、报名状态。
- **本社团活动报名列表（分页）**　活动名称、报名人、学号、报名时间、状态。

**活动签到（社团负责人、学生）**

- 发起签到（选择活动，设置签到时间范围）。
- **查看签到记录列表（分页）**　学生姓名、学号、签到时间、签到状态。

按专业/年级的参与频次统计。

**公告管理（管理员、社团管理中心老师）**

- **公告列表（分页）**　标题、发布人、发布时间、状态。
- **发布公告**　标题、内容（富文本编辑器）、封面图（图片上传）。

#### 系统设计

请求自上而下穿过各层，返回值再自下而上封装。跨域、登录态校验等横切逻辑放在拦截器 / 中间件中统一处理，避免在每个接口里重复编写。

## 界面截图

[![演示视频 00:28](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-126/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-126/01.jpg)
[![演示视频 00:38](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-126/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-126/02.jpg)

[![演示视频 00:56](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-126/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-126/03.jpg)
[![演示视频 01:47](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-126/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-126/04.jpg)

[![项目界面 5](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-126/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-126/05.jpg)
[![项目界面 6](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-126/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-126/06.jpg)

[![项目界面 7](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-126/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-126/07.jpg)
[![项目界面 8](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-126/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-126/08.jpg)

[![项目界面 9](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-126/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-126/09.jpg)
[![项目界面 10](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-126/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-126/10.jpg)

图片来自项目原始截图、演示视频截帧。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-126」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
