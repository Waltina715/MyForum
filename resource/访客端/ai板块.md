# ai相关接口

## 总结帖子内容
- 接口地址 /ai/summaryForum
  
- 请求参数
  | 参数名  | 说明     | 是否必填 |
  | ------- | -------- | -------- |
  | message | 帖子内容 | 必须     |


- 返回
  ```json
    {
        "status":"success",
        "code":200,
        "info":"请求成功",
        "data":"总结内容"
    }
  ```



## 用户对话

- 接口地址 /ai/streamMemory

- 请求参数

  | 参数名  | 说明     | 是否必填 |
  | ------- | -------- | -------- |
  | message | 帖子内容 | 必须     |
| id      | 上下文id | 必须     |
- 返回

  ```json
    {
        "status":"success",
        "code":200,
        "info":"请求成功",
        "data":"内容"
    }
  ```

