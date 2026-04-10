# Frontend Design Skill 设计

> 日期：2026-04-10
> 适用项目：`E:\code\news-project`
> 目标：基于用户提供的“Frontend Design Skill Documentation”，创建一个可被 Codex 直接触发和复用的全局 skill，用于生成具有明确审美方向、可上线质量、避免通用 AI 风格化套路的前端界面实现。

## 1. 背景

当前工作区内已经存在一个本地 skill：`skills/token-optimizer`，但其结构偏随意，包含 `README.md`、演示文件等不属于标准 skill 最小集的内容。与此同时，本机环境已经提供系统级 `skill-creator` 能力与配套脚本：

- `init_skill.py`
- `quick_validate.py`

用户本次明确提供了一份前端设计类 skill 的原始说明文本，其重点不是生成单个页面，而是沉淀为一个“可复用的设计与实现规范型 skill”。因此本次任务不应该直接改业务源码，而应创建一个全局 skill，供未来任意项目触发。

## 2. 目标与非目标

### 2.1 目标

本次设计必须满足以下目标：

1. 在全局目录 `C:\Users\李仕运\.codex\skills` 下创建新 skill，而不是放在当前仓库内。
2. skill 名称固定为 `frontend-design`，确保命名简洁、稳定、可触发。
3. skill 内容能够准确覆盖用户提供的能力范围：
   - 构建组件、页面、应用级前端界面
   - 强调鲜明审美方向与高完成度
   - 明确反对模板化、廉价 AI 风格
   - 要求直接输出可工作的生产级代码
4. skill 结构遵循 `skill-creator` 推荐的精简模式：
   - `SKILL.md`
   - `agents/openai.yaml`
   - `references/design-directions.md`
   - `references/implementation-checklist.md`
5. skill 通过 `quick_validate.py` 的基础校验。
6. 在当前仓库中留下设计文档，便于后续追踪与维护。

### 2.2 非目标

以下内容不在本次范围内：

1. 不为该 skill 捆绑前端脚手架模板、字体包、图片素材或 React/Vue 模板工程。
2. 不修改当前新闻项目的前后端业务代码。
3. 不重构已有 `skills/token-optimizer`，最多在影响分析中说明其不规范之处。
4. 不进行长时间 forward-testing 或派生多个子代理做压力测试；本次先完成结构化创建与基础校验。

## 3. 核心决策

### 3.1 存放位置

采用全局 skill 目录：

```text
C:\Users\李仕运\.codex\skills\frontend-design
```

选择该方案的原因：

- 该 skill 面向通用前端任务，不应与单一仓库绑定
- 全局目录更符合 Codex 的自动发现习惯
- 当前仓库只保留设计痕迹，不承担运行时依赖

### 3.2 资源目录策略

本次只创建 `references/`，不创建 `scripts/` 与 `assets/`。

原因如下：

1. 用户提供的是设计规范与工作流，不是高重复性自动化脚本需求。
2. 当前阶段没有明确的可复用模板资产；过早加入脚手架会让 skill 僵化。
3. `SKILL.md` 若塞入全部风格枚举，会迅速膨胀；拆到 `references/` 更利于渐进加载。

### 3.3 文档拆分策略

采用“主流程 + 引用细则”模式：

- `SKILL.md` 只保留触发条件、工作流程、硬约束、交付要求
- `references/design-directions.md` 承载风格方向与设计思考框架
- `references/implementation-checklist.md` 承载实现期检查项和反模式排查

这样可以兼顾触发精度与上下文成本，不把主 skill 文件写成一本废话大全。

## 4. Skill 结构设计

### 4.1 目录结构

最终目录结构如下：

```text
C:\Users\李仕运\.codex\skills\frontend-design/
├── SKILL.md
├── agents/
│   └── openai.yaml
└── references/
    ├── design-directions.md
    └── implementation-checklist.md
```

### 4.2 `SKILL.md` 设计

`SKILL.md` 使用极简但可执行的结构：

1. YAML frontmatter
   - `name: frontend-design`
   - `description:` 中完整写明“做什么”和“何时使用”
2. Overview
   - skill 的角色定位
3. Workflow
   - 先理解上下文
   - 决定一个明确且大胆的审美方向
   - 解释差异化卖点
   - 再输出真实可运行代码
4. Design Constraints
   - 字体、配色、动画、背景、空间布局、响应式、无障碍等要求
5. Reference Routing
   - 告诉 Codex 何时读取哪个 `references/` 文件
6. Done Criteria
   - 交付前必须检查的关键项

注意：

- 不在正文重复写“何时使用这个 skill”，这一信息必须集中在 frontmatter 的 `description`
- 使用祈使句和可执行语气，避免写成营销文案

### 4.3 `agents/openai.yaml` 设计

`agents/openai.yaml` 只写 UI 需要的最小信息：

- `display_name`
- `short_description`
- `default_prompt`

这些字段应与 skill 的真实能力严格一致，避免 UI 文案比 skill 本体还浮夸。

### 4.4 `references/design-directions.md` 设计

该文件负责承载创意与审美决策层内容，预计包含：

1. Purpose / Tone / Constraints / Differentiation 四联框架
2. 高对比风格方向列表与使用提示
3. Typography、Color、Motion、Composition、Background 设计方法
4. 如何找到“让人记住的一点”
5. 如何根据已有设计系统收敛而不是瞎炫技

### 4.5 `references/implementation-checklist.md` 设计

该文件负责承载实现期检查与落地约束，预计包含：

1. 生产质量最低要求
2. 响应式适配检查
3. 可访问性与交互反馈检查
4. 动效节制原则
5. 避免 AI 套路化设计的反模式清单
6. 最终自检清单

## 5. 触发语义设计

`frontend-design` 的 frontmatter 描述必须同时覆盖“能力”与“触发场景”。建议描述语义包含以下信息：

- 能做：创建高质量、可直接运行的前端界面与组件
- 何时用：用户要求构建网页、组件、仪表盘、落地页、应用界面、UI 重构、视觉升级
- 差异点：强调鲜明设计方向，避免通用模板感

这样做是为了让 skill 在以下请求中都更容易触发：

- “做一个后台仪表盘页面”
- “重做这个登录页视觉风格”
- “帮我搭一个有设计感的营销页”
- “把这个组件做得更高级，不要 AI 味”

## 6. 实施流程

实际执行按以下顺序进行：

1. 使用 `init_skill.py` 初始化 `frontend-design`
2. 补全 `SKILL.md`
3. 生成或更新 `agents/openai.yaml`
4. 创建 `references/design-directions.md`
5. 创建 `references/implementation-checklist.md`
6. 运行 `quick_validate.py`
7. 读取生成结果并做一次自检

## 7. 验证策略

本次采用“静态结构验证 + 内容一致性检查”两层验证：

### 7.1 静态结构验证

运行：

```text
python C:\Users\李仕运\.codex\skills\.system\skill-creator\scripts\quick_validate.py C:\Users\李仕运\.codex\skills\frontend-design
```

预期结果：

- `SKILL.md` 存在
- frontmatter 合法
- `name` 为合法 hyphen-case
- `description` 为字符串且长度合规

### 7.2 内容一致性检查

人工确认以下项目：

1. `SKILL.md` 是否把主工作流写清楚
2. `references/` 是否承担了细节而不是重复主文件
3. `openai.yaml` 是否与 skill 能力一致
4. 是否出现 README、示例垃圾文件、空目录等无关物

## 8. 修复影响分析

### 8.1 直接影响分析

- 本次新增的是全局 skill 目录，不修改当前项目源码，因此不会改变业务函数调用关系。
- 不涉及任何方法签名变更，也不会影响当前仓库内 Java、Vue、SQL 代码的运行路径。
- 设计文档仅新增到 `docs/superpowers/specs`，不会影响现有构建与运行。

### 8.2 间接影响分析

- 新 skill 可能影响未来 Codex 的技能触发选择，但这是预期行为，不是副作用。
- 若 skill 的 frontmatter 描述写得太宽，可能误触发到普通前端任务；因此必须在 description 中明确“需要高设计质量和鲜明方向”这一限定。
- 全局 skill 与仓库内 `skills/token-optimizer` 没有共享状态，不存在运行时耦合。

### 8.3 数据结构兼容性

- 本次不修改数据库结构
- 不修改接口返回结构
- 不修改现有配置文件
- skill 目录新增文件不依赖旧数据，因此不存在兼容性迁移问题

## 9. 风险与对策

### 9.1 风险：`SKILL.md` 过长

对策：

- 严控主文件长度
- 把大段风格说明拆入 `references/`

### 9.2 风险：skill 描述过泛导致误触发

对策：

- 在 `description` 中加入“distinctive / production-grade / avoid generic AI aesthetics”这类限定
- 明确其主要面向“build web components, pages, or applications”

### 9.3 风险：把规范写成空话

对策：

- 每条要求尽量转成动作导向表达
- 在 checklist 中要求“必须交付真实可运行代码”

## 10. 结论

本次最合理的交付是一个全局 `frontend-design` skill：结构精简、触发明确、主文件不过载、引用文件承担细节、可通过基础校验，并且不污染当前新闻项目源码。

后续在用户确认该设计文档无误后，再进入真正的 skill 创建与内容编写阶段。
