## 提测模板

## 基础信息
原始需求地址：`${企业微信在线文档url}`
提测分支：`${提测分支}`
涉及项目列表：`${涉及项目}`

## 提测范围：
充分阅读需求相关文档及spec文件，确认提测范围。

## 重点验证
充分阅读需求相关文档及spec文件，确认重点验证点。

## 相关配置项
### 数据字典

```json
-- home_super_box_config 首页超级大盒配置
[
    {
        "picUrl": "https://cdn.yqwh.com/5e6a7f0c-3e57-49da-aa59-b5cf69b0c650.jpg",
        "skipType": 1,
        "skipUrl": "/pagesProduct/superBoxDetail/index?boxId=1139248149081119831"
    },
    {
        "picUrl": "https://cdn.yqwh.com/5dcb5a20-46c2-4c8d-840a-2c9e8f17802d.jpg",
        "skipType": 1,
        "skipUrl": "/pagesProduct/superBoxDetail/index?boxId=1139278638881987584"
    }
]
```

### nacos配置
```yaml
## letsvan-biz-user.yml
rocketmq:
  topic: "letsvan-biz-user-topic"
```

### job配置
Handler：newActivityMessageTaskStatusJob
作用：扫描推送中任务，汇总订阅记录发送结果；无未处理记录时，将任务更新为已完成并回写 successCount、failCount。
参数示例：{"limit":100}
cron表达式：0 0 0 * * ?

### 数据库脚本
```sql
-- 初始化消息订阅数据
update member_message_remind
set remind_time = '2099-12-31 00:00:00',
    update_time = now()
where biz_type = 28
  and biz_id = -1
  and is_remind = 0
  and remind_time is null
  and deleted = 0;
```

## 接口清单
> ⚠️ 格式要求：每个接口用加粗标题行（含方法+路径），各属性（作用/请求方法/参数示例/响应示例/异常示例/说明）必须用 `- **属性名**：` 列表项逐行呈现，禁止连成一段纯文本——粘贴到企微文档时 Markdown 软换行会丢失、整段挤成一行。

### C端接口清单
**接口A：`GET /api/member/message/remind`**
- **作用**：获取消息订阅提醒列表
- **参数示例**：`{"biz_type":28,"biz_id":-1}`
- **响应示例**：`{"code":0,"msg":"success","data":[]}`
<hr />

### B端接口清单
**接口A：`GET /api/member/message/page`**
- **作用**：获取消息订阅提醒分页列表
- **参数示例**：`{"biz_type":28,"biz_id":-1,"page":1,"size":10}`
- **响应示例**：`{"code":0,"msg":"success","data":{"total":0,"records":[]}}`
<hr />