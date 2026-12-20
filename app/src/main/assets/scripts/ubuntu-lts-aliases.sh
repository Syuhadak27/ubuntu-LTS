# Ubuntu LTS default aliases and helpers, installed as
# /etc/profile.d/03-ubuntu-lts-aliases.sh by the app on every start.
# Put personal customisations in ~/.bashrc instead.

alias srv='python3 server.py'
alias cls='clear'
alias zz='exit'

# >>> GP FUNCTION >>>
gp() {
    echo "============================================="
    echo "          GIT ADD + COMMIT + PUSH"
    echo "============================================="

    # Commit lokal yang belum di-push
    if git rev-parse --is-inside-work-tree >/dev/null 2>&1; then
        CURRENT_BRANCH=$(git branch --show-current)
        if [ -n "$CURRENT_BRANCH" ]; then
            git fetch origin "$CURRENT_BRANCH" >/dev/null 2>&1
            AHEAD=$(git rev-list --count "origin/$CURRENT_BRANCH..HEAD" 2>/dev/null)
            AHEAD=${AHEAD:-0}
            if [ "$AHEAD" -gt 0 ]; then
                echo "[INFO] Ada $AHEAD commit lokal yang belum di-push."
                echo "[INFO] Melewati proses commit baru."
                echo ""
                echo "[PUSH] Mencoba push commit yang tertunda..."
                if git push; then
                    echo ""
                    echo "============================================="
                    echo "             PUSH BERHASIL!"
                    echo "============================================="
                    return 0
                else
                    echo ""
                    echo "[ERROR] Push masih gagal."
                    echo "[INFO] Commit lokal tetap aman."
                    return 1
                fi
            fi
        fi
    fi

    printf "Pesan commit: "
    read message
    if [ -z "$message" ]; then
        echo "[ERROR] Pesan commit tidak boleh kosong."
        return 1
    fi

    echo ""
    echo "[1/3] Git Add..."
    if ! git add .; then
        echo "[ERROR] Git Add gagal."
        return 1
    fi

    if git diff --cached --quiet; then
        echo "[INFO] Tidak ada perubahan baru."
        echo "[INFO] Melanjutkan ke push..."
    else
        echo "[2/3] Git Commit..."
        if ! git commit -m "$message"; then
            echo "[ERROR] Commit gagal."
            return 1
        fi
    fi

    echo "[3/3] Git Push..."
    if git push; then
        echo ""
        echo "============================================="
        echo "             PUSH BERHASIL!"
        echo "============================================="
    else
        echo ""
        echo "============================================="
        echo "              PUSH GAGAL"
        echo "============================================="
        echo "[INFO] Commit lokal tetap aman."
        echo "[INFO] Jalankan 'gp' lagi untuk retry."
        echo "============================================="
        return 1
    fi
}
# <<< GP FUNCTION <<<

# >>> GZ FUNCTION >>>
gz() {
    echo ""
    echo "============================================="
    echo "             GIT → ZIP"
    echo "============================================="

    printf "Commit ID: "
    read COMMIT
    if [ -z "$COMMIT" ]; then
        echo "[ERROR] Commit ID tidak boleh kosong."
        return 1
    fi

    if ! git cat-file -e "$COMMIT^{commit}" 2>/dev/null; then
        echo "[ERROR] Commit '$COMMIT' tidak ditemukan."
        return 1
    fi

    printf "Nama file: "
    read OUTPUT
    if [ -z "$OUTPUT" ]; then
        echo "[ERROR] Nama file tidak boleh kosong."
        return 1
    fi

    OUTPUT="../${OUTPUT}.zip"
    echo ""
    echo "[INFO] Membuat ZIP..."
    echo "[COMMIT] $COMMIT"
    echo "[FILE]   $OUTPUT"

    if git archive --format=zip --output="$OUTPUT" "$COMMIT"; then
        echo ""
        echo "============================================="
        echo "             ZIP BERHASIL!"
        echo "============================================="
        echo " File: $OUTPUT"
        echo "============================================="
    else
        echo ""
        echo "[ERROR] Gagal membuat ZIP."
        return 1
    fi
}
# <<< GZ FUNCTION <<<
