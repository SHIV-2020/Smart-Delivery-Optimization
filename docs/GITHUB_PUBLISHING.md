# Publish the project to GitHub (Windows)

## 1. Create a repository on GitHub
1. Sign in at https://github.com.
2. Click **New repository**.
3. Name it `smart-delivery-route-optimization`.
4. Choose Public or Private as instructed by your institution.
5. Do not initialize with a README, `.gitignore` or license because this project already contains a README and ignore file.

## 2. Review files before publishing
Open the project root in VS Code or File Explorer. Confirm `README.md`, `backend`, `frontend`, `database`, `data` and `docs` are present. Do not include:
- MySQL passwords, API keys, `.env` files or personal credentials.
- `node_modules`, `target`, `dist`, IDE caches or log files.
- Student personal data unless required and approved. The supplied academic dataset is included for this project; follow your institution's sharing rules.

## 3. Initialize Git and commit
Open PowerShell in the project root:
```powershell
git init
git status
git add .
git status
git commit -m "Initial commit: LogiSmart delivery optimization project"
```
If Git asks for identity:
```powershell
git config --global user.name "Your Name"
git config --global user.email "your-email@example.com"
```
Then repeat the commit.

## 4. Connect the GitHub repository and push
Replace `YOUR_GITHUB_USERNAME` with your account name:
```powershell
git branch -M main
git remote add origin https://github.com/YOUR_GITHUB_USERNAME/smart-delivery-route-optimization.git
git remote -v
git push -u origin main
```
Git Credential Manager may open a browser to authenticate. Never paste a password or token into source files.

## 5. Future updates
After editing code or documentation:
```powershell
git status
git add .
git commit -m "Describe the change"
git push
```

## 6. Add repository evidence to the submission
Copy the GitHub repository URL into your LMS submission or workbook evidence field if requested. Ensure README explains prerequisites, database import, backend startup, frontend startup, API endpoints, algorithm assumptions and known limitations. Ask a reviewer to clone the repository and follow the Windows setup guide.
