# 铆接工艺编辑与ITP质量计划控制系统 - API设计文档

## 1. 工艺卡管理 API

### 1.1 创建工艺卡
- **接口**: `POST /api/process/card/create`
- **描述**: 创建新的工艺卡
- **请求体**:
```json
{
  "cardCode": "PC-2024-001",
  "cardName": "机身蒙皮铆接工艺卡",
  "version": "V1.0",
  "productModel": "C919-01",
  "productName": "C919客机机身蒙皮",
  "applicableScope": "机身前段蒙皮铆接",
  "applicableWorkshop": "铆接车间一",
  "processType": 1,
  "compiler": "张工",
  "compileDate": "2024-01-01"
}
```

### 1.2 更新工艺卡
- **接口**: `PUT /api/process/card/update`
- **描述**: 更新工艺卡信息（仅草稿状态可修改）

### 1.3 删除工艺卡
- **接口**: `DELETE /api/process/card/delete/{id}`
- **描述**: 删除工艺卡（逻辑删除）

### 1.4 查询工艺卡
- **接口**: `GET /api/process/card/get/{id}`
- **描述**: 根据ID查询工艺卡详情

### 1.5 查询工艺卡列表
- **接口**: `GET /api/process/card/list`
- **参数**:
  - cardCode: 工艺卡编号（模糊查询）
  - cardName: 工艺卡名称（模糊查询）
  - status: 状态
  - pageNum: 页码
  - pageSize: 每页数量

### 1.6 提交审批
- **接口**: `POST /api/process/card/submit/{id}`
- **描述**: 提交工艺卡审批

### 1.7 锁定/解锁工艺卡
- **接口**: `POST /api/process/card/lock/{id}`
- **接口**: `POST /api/process/card/unlock/{id}`
- **描述**: 锁定或解锁工艺卡，防止编辑冲突

### 1.8 发布工艺卡
- **接口**: `POST /api/process/card/publish/{id}`
- **描述**: 发布已审批的工艺卡到生产系统

### 1.9 作废工艺卡
- **接口**: `POST /api/process/card/obsolete/{id}`
- **描述**: 作废已发布的工艺卡

## 2. 工序管理 API

### 2.1 创建工序
- **接口**: `POST /api/process/step/create`
- **请求体**:
```json
{
  "cardId": 1,
  "stepCode": "S001",
  "stepName": "蒙皮清洁",
  "stepType": "前处理",
  "stepOrder": 1,
  "stepDescription": "清洁蒙皮表面，去除油污",
  "operationRequirement": "使用专用清洁剂擦拭表面",
  "standardTime": 30,
  "prepareTime": 10,
  "skillRequirement": "初级工",
  "personnelCount": 2
}
```

### 2.2 更新工序
- **接口**: `PUT /api/process/step/update`

### 2.3 删除工序
- **接口**: `DELETE /api/process/step/delete/{id}`

### 2.4 查询工序
- **接口**: `GET /api/process/step/get/{id}`

### 2.5 查询工序列表
- **接口**: `GET /api/process/step/listByCardId/{cardId}`
- **描述**: 根据工艺卡ID查询所有工序

### 2.6 调整工序顺序
- **接口**: `POST /api/process/step/reorder`
- **参数**:
  - stepId: 工序ID
  - newOrder: 新的顺序号

### 2.7 复制工序
- **接口**: `POST /api/process/step/copy/{id}`
- **描述**: 复制现有工序

## 3. 工序参数管理 API

### 3.1 添加工序参数
- **接口**: `POST /api/process/parameter/create`
- **请求体**:
```json
{
  "stepId": 1,
  "paramType": 1,
  "paramName": "铆钉直径",
  "paramCode": "RIVET_DIAMETER",
  "paramValue": "4.0",
  "paramUnit": "mm",
  "standardValue": "4.0",
  "upperLimit": "4.1",
  "lowerLimit": "3.9",
  "required": 1
}
```

### 3.2 批量导入参数
- **接口**: `POST /api/process/parameter/batchImport`
- **描述**: 从Excel批量导入工序参数

## 4. ITP计划管理 API

### 4.1 创建ITP计划
- **接口**: `POST /api/itp/plan/create`
- **请求体**:
```json
{
  "itpCode": "ITP-2024-001",
  "itpName": "机身蒙皮铆接质量检验计划",
  "version": "V1.0",
  "cardId": 1,
  "cardCode": "PC-2024-001",
  "productModel": "C919-01",
  "productName": "C919客机机身蒙皮",
  "qualityStandard": "GB/T 3190-2020",
  "compiler": "李工"
}
```

### 4.2 查询ITP计划列表
- **接口**: `GET /api/itp/plan/list`

### 4.3 根据工艺卡查询ITP
- **接口**: `GET /api/itp/plan/getByCardId/{cardId}`

### 4.4 发布ITP计划
- **接口**: `POST /api/itp/plan/publish/{id}`

### 4.5 导出ITP计划
- **接口**: `GET /api/itp/plan/export/{id}`
- **描述**: 导出ITP计划为PDF或Excel

## 5. 检验点管理 API

### 5.1 创建检验点
- **接口**: `POST /api/itp/point/create`
- **请求体**:
```json
{
  "itpId": 1,
  "stepId": 2,
  "pointCode": "IP-001",
  "pointName": "铆接前检查",
  "inspectionStage": "H",
  "inspectionTiming": 1,
  "inspectionType": 1,
  "inspectionFrequency": "100%",
  "selfInspection": 1,
  "inspectorCheck": 1,
  "pointOrder": 1
}
```

### 5.2 查询检验点列表
- **接口**: `GET /api/itp/point/listByItpId/{itpId}`

## 6. 检验项目管理 API

### 6.1 创建检验项目
- **接口**: `POST /api/itp/item/create`
- **请求体**:
```json
{
  "pointId": 1,
  "itemCode": "II-001",
  "itemName": "铆钉孔直径检查",
  "itemContent": "检查铆钉孔直径是否符合要求",
  "inspectionMethod": "游标卡尺测量",
  "inspectionStandard": "GB/T 3190-2020",
  "acceptanceCriteria": "直径4.0±0.1mm",
  "inspectionEquipment": "游标卡尺(精度0.02mm)",
  "isKeyItem": 1,
  "itemOrder": 1
}
```

### 6.2 查询检验项目列表
- **接口**: `GET /api/itp/item/listByPointId/{pointId}`

## 7. 生产任务管理 API

### 7.1 创建生产任务
- **接口**: `POST /api/production/task/create`
- **请求体**:
```json
{
  "taskCode": "TASK-2024-001",
  "taskName": "C919机身蒙皮铆接任务",
  "cardId": 1,
  "cardCode": "PC-2024-001",
  "itpId": 1,
  "itpCode": "ITP-2024-001",
  "productModel": "C919-01",
  "productName": "C919客机机身蒙皮",
  "quantity": 10,
  "planStartTime": "2024-01-10 08:00:00",
  "planEndTime": "2024-01-20 18:00:00",
  "workshop": "铆接车间一",
  "team": "A班组",
  "leader": "王组长",
  "priority": 3
}
```

### 7.2 查询任务列表
- **接口**: `GET /api/production/task/list`

### 7.3 开始任务
- **接口**: `POST /api/production/task/start/{id}`

### 7.4 暂停任务
- **接口**: `POST /api/production/task/pause/{id}`

### 7.5 完成任务
- **接口**: `POST /api/production/task/complete/{id}`

### 7.6 分配任务
- **接口**: `POST /api/production/task/assign/{id}`
- **参数**:
  - workshop: 车间
  - team: 班组
  - leader: 负责人

### 7.7 查询任务进度
- **接口**: `GET /api/production/task/progress/{id}`
- **响应**:
```json
{
  "code": 200,
  "data": {
    "taskId": 1,
    "taskCode": "TASK-2024-001",
    "totalSteps": 10,
    "completedSteps": 5,
    "progress": 50,
    "quantity": 10,
    "completedQuantity": 5,
    "qualifiedQuantity": 5,
    "unqualifiedQuantity": 0
  }
}
```

### 7.8 任务统计
- **接口**: `GET /api/production/task/statistics`
- **描述**: 统计任务完成情况、合格率等

## 8. 执行记录管理 API

### 8.1 创建执行记录
- **接口**: `POST /api/production/execution/create`
- **请求体**:
```json
{
  "taskId": 1,
  "stepId": 2,
  "stepCode": "S002",
  "stepName": "铆接作业",
  "executor": "张师傅",
  "executorId": 1001,
  "startTime": "2024-01-10 09:00:00",
  "equipment": "铆接机-001",
  "quantity": 5
}
```

### 8.2 完成执行记录
- **接口**: `POST /api/production/execution/complete/{id}`
- **请求体**:
```json
{
  "endTime": "2024-01-10 11:30:00",
  "actualTime": 150,
  "parameterData": "{\"pressure\": 120, \"temperature\": 25}",
  "qualifiedQuantity": 5,
  "unqualifiedQuantity": 0,
  "result": 1
}
```

### 8.3 查询执行记录
- **接口**: `GET /api/production/execution/listByTaskId/{taskId}`

### 8.4 记录异常
- **接口**: `POST /api/production/execution/recordAbnormal/{id}`
- **参数**:
  - abnormalSituation: 异常情况描述

## 9. 检验记录管理 API

### 9.1 创建检验记录
- **接口**: `POST /api/production/inspection/create`
- **请求体**:
```json
{
  "taskId": 1,
  "executionId": 1,
  "pointId": 1,
  "itemId": 1,
  "inspector": "李检验员",
  "inspectorId": 2001,
  "inspectionTime": "2024-01-10 11:45:00",
  "inspectionQuantity": 5,
  "qualifiedQuantity": 5,
  "unqualifiedQuantity": 0,
  "inspectionData": "{\"diameter\": [4.0, 4.1, 3.9, 4.0, 4.0]}",
  "result": 1,
  "inspectionEquipment": "游标卡尺-001"
}
```

### 9.2 处理不合格品
- **接口**: `POST /api/production/inspection/handleDefect/{id}`
- **请求体**:
```json
{
  "defectDescription": "铆钉孔直径偏大0.2mm",
  "handleMethod": 1,
  "handleDescription": "重新钻孔，更换铆钉"
}
```

### 9.3 查询检验记录
- **接口**: `GET /api/production/inspection/listByTaskId/{taskId}`

### 9.4 审核检验记录
- **接口**: `POST /api/production/inspection/review/{id}`

### 9.5 质量统计
- **接口**: `GET /api/production/inspection/statistics`
- **描述**: 统计合格率、不合格原因分布等

## 10. 审批流程管理 API

### 10.1 提交审批
- **接口**: `POST /api/approval/submit`
- **请求体**:
```json
{
  "flowType": 1,
  "businessId": 1,
  "businessCode": "PC-2024-001",
  "approvers": ["张经理", "李总工", "王总"]
}
```

### 10.2 审批处理
- **接口**: `POST /api/approval/handle/{nodeId}`
- **请求体**:
```json
{
  "approveResult": 1,
  "approveOpinion": "工艺设计合理，同意通过"
}
```

### 10.3 查询待审批列表
- **接口**: `GET /api/approval/pending`
- **描述**: 查询当前用户待审批的项目

### 10.4 查询审批历史
- **接口**: `GET /api/approval/history/{businessId}`

### 10.5 撤回审批
- **接口**: `POST /api/approval/withdraw/{flowId}`

## 11. 系统管理 API

### 11.1 用户管理
- `POST /api/system/user/create` - 创建用户
- `PUT /api/system/user/update` - 更新用户
- `DELETE /api/system/user/delete/{id}` - 删除用户
- `GET /api/system/user/list` - 查询用户列表

### 11.2 角色管理
- `POST /api/system/role/create` - 创建角色
- `PUT /api/system/role/update` - 更新角色
- `GET /api/system/role/list` - 查询角色列表

### 11.3 权限管理
- `POST /api/system/permission/assign` - 分配权限

### 11.4 字典管理
- `GET /api/system/dict/list` - 查询字典列表
- `POST /api/system/dict/create` - 创建字典

### 11.5 操作日志
- `GET /api/system/log/list` - 查询操作日志

## 通用响应格式

### 成功响应
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": 1704067200000
}
```

### 失败响应
```json
{
  "code": 500,
  "message": "操作失败",
  "data": null,
  "timestamp": 1704067200000
}
```

### 分页响应
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  },
  "timestamp": 1704067200000
}
```

## 状态码说明

- **200**: 操作成功
- **400**: 参数错误
- **401**: 未授权
- **403**: 禁止访问
- **404**: 资源不存在
- **500**: 服务器错误
- **5001-5999**: 业务错误码（见ResultCode枚举）
