#!/data/data/com.termux/files/usr/bin/bash
set -Eeuo pipefail

# Run from Termux:
# bash /path/to/Adeyati-Full-Source/tools/termux_replace_and_push.sh /path/to/existing/Adeyati-GitHub-Actions-source

SOURCE_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
REPO_DIR="${1:-$PWD}"
REPO_DIR="$(cd "$REPO_DIR" && pwd)"

fail() { echo "ERROR: $*" >&2; exit 1; }

[[ -f "$SOURCE_ROOT/settings.gradle.kts" ]] || fail "ملف المصدر غير مكتمل: settings.gradle.kts غير موجود."
[[ -f "$SOURCE_ROOT/app/build.gradle.kts" ]] || fail "app/build.gradle.kts غير موجود."
[[ -f "$SOURCE_ROOT/README.md" ]] || fail "README.md غير موجود."
[[ -f "$SOURCE_ROOT/.github/workflows/android-ci.yml" ]] || fail "ملف GitHub Actions غير موجود."
[[ -d "$REPO_DIR/.git" ]] || fail "المسار الهدف ليس مستودع Git موجودًا: $REPO_DIR"
[[ "$SOURCE_ROOT" != "$REPO_DIR" ]] || fail "شغّل السكربت من حزمة المصدر وحدد مجلد المستودع القديم كوسيط."

cd "$REPO_DIR"
REMOTE_URL="$(git remote get-url origin 2>/dev/null || true)"
[[ "$REMOTE_URL" == *"mazenalazey-lab/Adeyati-Islamic-App"* ]] || {
  echo "المستودع الحالي: $REMOTE_URL"
  fail "توقف للحماية: origin لا يطابق مستودع Adeyati-Islamic-App المتوقع."
}

BRANCH="$(git branch --show-current)"
[[ -n "$BRANCH" ]] || fail "لا يوجد فرع Git حالي."
STAMP="$(date +%Y%m%d-%H%M%S)"
BACKUP_BRANCH="backup/before-full-source-replace-$STAMP"

echo "المصدر: $SOURCE_ROOT"
echo "المستودع: $REPO_DIR"
echo "Remote: $REMOTE_URL"
echo "Branch: $BRANCH"
echo
echo "سيتم استبدال ملفات المشروع المتتبعة بالمصدر الجديد."
echo "سيبقى مجلد .git وسجل الالتزامات، وسيتم إنشاء فرع احتياطي قبل التعديل."
read -r -p "للمتابعة اكتب REPLACE ثم Enter: " ANSWER
[[ "$ANSWER" == "REPLACE" ]] || fail "ألغيت العملية دون تغيير."

git status --short
if [[ -n "$(git status --porcelain)" ]]; then
  fail "المستودع يحتوي تغييرات محلية غير محفوظة. احفظها أو انسخها احتياطيًا أولاً ثم أعد التشغيل."
fi

git branch "$BACKUP_BRANCH"
echo "تم إنشاء النسخة الاحتياطية: $BACKUP_BRANCH"

# Remove only files tracked by Git. The .git directory and untracked user files are not deleted.
git ls-files -z | while IFS= read -r -d '' FILE; do
  rm -f -- "$REPO_DIR/$FILE"
done

# Copy the complete prepared source tree, including hidden files, but never copy its .git folder.
find "$SOURCE_ROOT" -mindepth 1 -maxdepth 1 ! -name ".git" -exec cp -a {} "$REPO_DIR/" \;

cd "$REPO_DIR"

echo
echo "تشغيل فحوصات بيانات القرآن والتجويد والأدعية..."
PYTHON_BIN="$(command -v python3 || command -v python || true)"
[[ -n "$PYTHON_BIN" ]] || fail "Python غير مثبت في Termux. ثبّته بالأمر: pkg install python"
"$PYTHON_BIN" validation/validate_quran.py
"$PYTHON_BIN" validation/validate_tajweed.py
"$PYTHON_BIN" validation/validate_categories.py
"$PYTHON_BIN" validation/validate_quranic_duas.py
"$PYTHON_BIN" validation/validate_prophets_duas.py
"$PYTHON_BIN" scripts/validate_assets.py

git diff --check
echo
echo "تم اجتياز فحوصات البيانات وGit diff --check."
echo "فحص وبناء Kotlin/Android النهائي سيتم عبر GitHub Actions بعد الدفع."
echo

git add -A
git status --short
git diff --cached --stat

if git diff --cached --quiet; then
  echo "لا توجد تغييرات جديدة لرفعها."
  exit 0
fi

read -r -p "اكتب PUSH لعمل commit ورفع الاستبدال إلى GitHub: " PUSH_ANSWER
[[ "$PUSH_ANSWER" == "PUSH" ]] || fail "لم يتم الرفع. التغييرات بقيت محلية ويمكن مراجعتها."

git commit -m "Replace repository with complete Adeyati source and refreshed Quran reader"
git push -u origin "$BRANCH"

echo
echo "تم رفع الملفات. افتح Actions وتأكد من نجاح Android CI قبل اعتماد APK."
echo "فرع النسخة الاحتياطية المحلي: $BACKUP_BRANCH"
