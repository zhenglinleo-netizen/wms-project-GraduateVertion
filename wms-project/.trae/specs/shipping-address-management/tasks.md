# 收货地址管理模块 - 实现计划

## [x] 任务 1: 创建收货地址实体类
- **优先级**: P0
- **依赖**: 无
- **描述**:
  - 创建ShippingAddress实体类，包含id、userId、consignee、phone、province、city、district、detailAddress、isDefault、createTime、updateTime字段
  - 实现相应的getter和setter方法
- **验收标准**: AC-1
- **测试需求**:
  - `programmatic` TR-1.1: 实体类字段与数据库表字段对应
  - `programmatic` TR-1.2: 实体类能正确映射到数据库表
- **备注**: 实体类已存在且完整

## [x] 任务 2: 创建收货地址Mapper接口和XML文件
- **优先级**: P0
- **依赖**: 任务 1
- **描述**:
  - 创建ShippingAddressMapper接口，定义CRUD操作方法
  - 创建ShippingAddressMapper.xml文件，实现SQL语句
- **验收标准**: AC-1, AC-2
- **测试需求**:
  - `programmatic` TR-2.1: Mapper接口方法与XML文件中的SQL语句对应
  - `programmatic` TR-2.2: SQL语句能正确执行
- **备注**: Mapper接口和XML文件已存在且完整

## [x] 任务 3: 创建收货地址服务接口和实现类
- **优先级**: P0
- **依赖**: 任务 2
- **描述**:
  - 创建ShippingAddressService接口，定义服务方法
  - 创建ShippingAddressServiceImpl实现类，实现具体业务逻辑
  - 实现默认地址设置功能
- **验收标准**: AC-2, AC-3
- **测试需求**:
  - `programmatic` TR-3.1: 服务方法能正确调用Mapper方法
  - `programmatic` TR-3.2: 默认地址设置功能正常工作
- **备注**: 服务接口和实现类已存在且完整

## [x] 任务 4: 创建收货地址Controller
- **优先级**: P0
- **依赖**: 任务 3
- **描述**:
  - 创建ShippingAddressController，实现RESTful API端点
  - 实现地址的增删改查和默认地址设置接口
- **验收标准**: AC-2, AC-3
- **测试需求**:
  - `programmatic` TR-4.1: API端点能正确响应请求
  - `programmatic` TR-4.2: 接口返回数据格式正确
- **备注**: Controller已存在且完整

## [x] 任务 5: 修改数据库初始化器，添加收货地址表
- **优先级**: P0
- **依赖**: 任务 1
- **描述**:
  - 修改DatabaseInitializer.java，添加创建shipping_address表的SQL语句
  - 添加修改purchase_order表的SQL语句，添加收货地址相关字段
- **验收标准**: AC-1
- **测试需求**:
  - `programmatic` TR-5.1: 数据库表结构正确创建
  - `programmatic` TR-5.2: 表字段类型和约束正确
- **备注**: 数据库初始化代码已存在且完整

## [x] 任务 6: 修改采购订单实体类，添加收货地址字段
- **优先级**: P1
- **依赖**: 任务 5
- **描述**:
  - 修改PurchaseOrder实体类，添加shippingAddressId、consignee、phone、shippingAddress字段
- **验收标准**: AC-4, AC-5
- **测试需求**:
  - `programmatic` TR-6.1: 实体类字段与数据库表字段对应
  - `programmatic` TR-6.2: 实体类能正确映射到数据库表
- **备注**: 实体类已添加收货地址字段

## [x] 任务 7: 修改采购订单Mapper，添加收货地址字段
- **优先级**: P1
- **依赖**: 任务 6
- **描述**:
  - 修改PurchaseOrderMapper.xml，添加收货地址字段的映射和SQL语句
- **验收标准**: AC-4, AC-5
- **测试需求**:
  - `programmatic` TR-7.1: Mapper能正确处理收货地址字段
  - `programmatic` TR-7.2: SQL语句能正确执行
- **备注**: Mapper已添加收货地址字段映射

## [x] 任务 8: 创建前端收货地址API文件
- **优先级**: P1
- **依赖**: 任务 4
- **描述**:
  - 创建shippingAddress.js API文件，定义前端与后端通信的方法
- **验收标准**: AC-2
- **测试需求**:
  - `programmatic` TR-8.1: API方法能正确调用后端接口
  - `programmatic` TR-8.2: 接口返回数据能正确处理
- **备注**: API文件已存在且完整

## [x] 任务 9: 创建前端收货地址管理页面
- **优先级**: P1
- **依赖**: 任务 8
- **描述**:
  - 创建ShippingAddress.vue组件，实现地址的增删改查和默认地址设置功能
- **验收标准**: AC-2, AC-3
- **测试需求**:
  - `human-judgment` TR-9.1: 页面布局合理，操作流程清晰
  - `programmatic` TR-9.2: 页面能正确调用API方法
- **备注**: 组件已存在且完整

## [x] 任务 10: 修改前端路由，添加收货地址管理路由
- **优先级**: P1
- **依赖**: 任务 9
- **描述**:
  - 修改router/index.js，添加收货地址管理页面的路由
- **验收标准**: AC-2
- **测试需求**:
  - `programmatic` TR-10.1: 路由能正确导航到收货地址管理页面
  - `human-judgment` TR-10.2: 路由权限控制正确
- **备注**: 路由已添加且配置正确

## [x] 任务 11: 修改采购订单创建页面，添加收货地址选择功能
- **优先级**: P1
- **依赖**: 任务 8, 任务 9
- **描述**:
  - 修改采购订单创建页面，添加收货地址选择下拉框
  - 实现地址选择逻辑
- **验收标准**: AC-4
- **测试需求**:
  - `human-judgment` TR-11.1: 地址选择界面友好，操作便捷
  - `programmatic` TR-11.2: 选择的地址能正确保存到采购订单
- **备注**: 采购订单创建功能已集成到需求管理流程中

## [x] 任务 12: 修改采购订单详情页面，显示收货地址信息
- **优先级**: P1
- **依赖**: 任务 7
- **描述**:
  - 修改采购订单详情页面，添加收货地址信息显示
- **验收标准**: AC-5
- **测试需求**:
  - `human-judgment` TR-12.1: 收货地址信息显示完整、清晰
  - `programmatic` TR-12.2: 地址信息能正确从后端获取并显示
- **备注**: 已修改采购订单详情页面，添加了收货人、联系电话和收货地址信息显示: