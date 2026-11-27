# 推送 index-ai-app 到 GitHub

这个 zip 里带着完整的 git 仓库（含 `.git`，作者已匿名为 `index-ai`），解压后可以直接推送，
不需要重新 commit。

## 1. 解压

```bash
unzip index-ai-app-repo.zip
cd index-ai-app
```

## 2. 建库（把 <TOKEN> 换成一个只有 repo 权限的 PAT）

```bash
curl -sS -X POST https://api.github.com/user/repos \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Accept: application/vnd.github+json" \
  -d '{"name":"index-ai-app","description":"Index AI：离线单文件网页应用 + 最小 Android WebView 宿主","private":false,"has_issues":true,"has_wiki":false}'
```

返回 JSON 里的 `full_name`（形如 `yourname/index-ai-app`）就是仓库全名。

## 3. 推送（令牌只出现在这一条命令里，不会写进 .git/config）

```bash
git remote add origin https://github.com/<USER>/index-ai-app.git
git -c http.extraheader="Authorization: Bearer <TOKEN>" push -u origin main
git remote get-url origin      # 确认远端 URL 不含令牌
```

## 4. 核对

```bash
curl -sS https://api.github.com/repos/<USER>/index-ai-app \
  -H "Authorization: Bearer <TOKEN>" | grep -E '"name"|"private"|"size"'
curl -sS https://api.github.com/repos/<USER>/index-ai-app/commits \
  -H "Authorization: Bearer <TOKEN>" | grep -E '"message"|"name"|"email"' | head -5
```

期望：`"name": "index-ai-app"`、`"private": false`，提交作者是 `index-ai` / `index-ai@users.noreply.github.com`。

## 注意

- 仓库 25MB / 1065 个文件，其中 `apk-unpacked/` 是原 APK 的解包归档，含第三方打包器的二进制；
  其版权归各自所有者，不在 MIT 范围内，详见仓库内 `NOTICE.md`。
- 想要一个更轻、只含自写内容的仓库：推送前 `rm -rf apk-unpacked && git add -A && git commit -m "chore: drop apk-unpacked"`。
