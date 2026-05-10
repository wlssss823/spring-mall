# Data Flow Diagram (DFD) - mall

This DFD is derived from controllers, services, mappers, and configuration in the current codebase.

**Context DFD**
```mermaid
flowchart LR
  user[User]
  admin[Admin]

  subgraph MallSystem[mall system]
    p_auth((Auth & Session))
    p_catalog((Catalog & Product))
    p_category((Category))
    p_cart((Cart))
    p_banner((Banner))
    p_upload((File Upload))
    p_captcha((Captcha))

    db[(MySQL: mall)]
    sess[(HTTP Session)]
    fs[(Local File Storage)]
  end

  user -->|login, register, profile| p_auth
  p_auth <--> db
  p_auth <--> sess

  user -->|captcha request| p_captcha
  p_captcha --> sess
  p_captcha -->|captcha image| user

  user -->|browse products/categories| p_catalog
  p_catalog <--> db
  user -->|cart ops| p_cart
  p_cart <--> db
  user -->|banner list| p_banner
  p_banner <--> db

  admin -->|user admin| p_auth
  admin -->|product admin| p_catalog
  admin -->|category admin| p_category
  p_category <--> db
  admin -->|banner admin| p_banner
  admin -->|upload banner image| p_upload
  p_upload <--> db
  p_upload <--> fs
  p_upload <--> sess
```

**Level 1 DFD**
```mermaid
flowchart LR
  user[User]
  admin[Admin]

  p1((P1 Auth & User Profile))
  p2((P2 Admin User Mgmt))
  p3((P3 Product))
  p4((P4 Category))
  p5((P5 Cart))
  p6((P6 Banner))
  p7((P7 File Upload))
  p8((P8 Captcha))

  db_user[(MySQL: tb_admin_user)]
  db_goods[(MySQL: tb_goods_info)]
  db_cat[(MySQL: tb_goods_category)]
  db_cart[(MySQL: cart)]
  db_banner[(MySQL: banner)]
  db_upload[(MySQL: file_upload_record)]
  sess[(HTTP Session)]
  fs[(Local File Storage: banner-img)]

  user -->|login, register, change password/name, logout| p1
  p1 <--> db_user
  p1 <--> sess

  admin -->|list/update/delete users| p2
  p2 <--> db_user

  user -->|list/view products| p3
  admin -->|add/update/delete products, on/off shelf| p3
  p3 <--> db_goods

  user -->|list categories| p4
  admin -->|add/update/delete categories| p4
  p4 <--> db_cat

  user -->|cart list/update/delete/insert/count| p5
  p5 <--> db_cart
  p5 --> db_goods

  user -->|banner list| p6
  admin -->|banner CRUD| p6
  p6 <--> db_banner

  admin -->|upload image| p7
  sess --> p7
  p7 --> db_upload
  p7 --> fs

  user -->|captcha request| p8
  p8 --> sess
  p8 -->|captcha image| user
```

**Process to Code Map**
| Process | Controllers | Services | Data Stores |
| --- | --- | --- | --- |
| P1 Auth & User Profile | UserController | AdminUserServiceMapperImp | tb_admin_user, HTTP Session |
| P2 Admin User Mgmt | AdminController | AdminUserServiceMapperImp | tb_admin_user |
| P3 Product | GoodController | GoodServiceMapperImp | tb_goods_info |
| P4 Category | CategoryController | CategoryServiceMapperImp | tb_goods_category |
| P5 Cart | CartController | CartServiceMapperImp | cart, tb_goods_info |
| P6 Banner | BannerController | BannerServiceMapperImp | banner |
| P7 File Upload | UploadFileController | UploadServiceImpl | file_upload_record, Local FS |
| P8 Captcha | CaptchaController | n/a | HTTP Session |
