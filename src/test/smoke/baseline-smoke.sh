#!/usr/bin/env bash
# Baseline smoke transcript for the Java shell (M1-01 AC0).
# Usage: baseline-smoke.sh <launch command>   e.g.
#   baseline-smoke.sh "java -cp /abs/classes src.Main"
#   baseline-smoke.sh /abs/path/build/install/java-shell/bin/java-shell
# The launch command is word-split (no shell quoting); paths in it must be
# absolute because each case runs from a fresh temporary working directory.
# Compares stdout (exact), stderr class (empty, or "Exception in thread "main"
# <type>: <message>" as the first line; line numbers ignored) and exit code
# against .agents/reports/baseline-tester.md. Exit 0 = all pinned, 1 = a mismatch.
set -u
[ $# -ge 1 ] || { echo "usage: $0 <launch command>" >&2; exit 2; }
read -r -a LAUNCH <<<"$*"

work=$(mktemp -d) || exit 2
trap 'rm -rf "$work"' EXIT
cd "$work" || exit 2
cwd=$(pwd -P)
ls_path=$(command -v ls)
fails=0

# check <name> <stdin> <expected stdout> <expected stderr: "" or "Type: message"> <expected exit>
check() {
  local name=$1 input=$2 want_out=$3 want_err=$4 want_rc=$5
  local out err rc first=""
  out=$(printf '%b' "$input" | "${LAUNCH[@]}" 2>"$work/.err"; echo "rc=$?")
  rc=${out##*rc=}; out=${out%rc=*}
  err=$(cat "$work/.err")
  local bad=""; first=${err%%$'\n'*}
  [ "$out" == "$want_out" ] || bad+=" stdout"
  [ "$rc" == "$want_rc" ] || bad+=" exit($rc!=$want_rc)"
  if [ -z "$want_err" ]; then
    [ -z "$err" ] || bad+=" stderr(not empty)"
  else
    first=${err%%$'\n'*}
    [ "$first" == "Exception in thread \"main\" $want_err" ] || bad+=" stderr-class"
    case "$err" in *$'\n\tat '*) ;; *) bad+=" stderr-no-stack-trace" ;; esac
  fi
  if [ -z "$bad" ]; then
    echo "PASS $name"
  else
    echo "FAIL $name:$bad"
    printf '  want stdout: %q\n  got  stdout: %q\n  want stderr: %q\n  got  stderr: %q\n' \
      "$want_out" "$out" "$want_err" "$first"
    fails=$((fails + 1))
  fi
}

# Main script (the prompt "$ " is printed with no newline before every read).
main_in='echo hello   world\necho '\''a  b'\'' "c\\"d"\ntype echo\ntype ls\ntype nosuchcmd\npwd\ncd /tmp\npwd\ncd /nonexistent\nnosuchcmd\nexit\n'
main_out="\$ hello world
\$ a  b c\"d
\$ echo is a shell builtin
\$ ls is $ls_path
\$ nosuchcmd: not found
\$ $cwd
\$ \$ /tmp
\$ cd: /nonexistent: No such file or directory
\$ nosuchcmd: command not found
\$ "
check main-script "$main_in" "$main_out" "" 0

# Crash cases (suspected bugs, pinned as they are today).
check empty-line      '\n'        '$ '       'java.lang.IndexOutOfBoundsException: Index 0 out of bounds for length 0' 1
check cd-no-argument  'cd\n'      '$ '       'java.lang.IndexOutOfBoundsException: Index 1 out of bounds for length 1' 1
check type-no-argument 'type\n'   '$ '       'java.lang.IndexOutOfBoundsException: Index 1 out of bounds for length 1' 1
check eof-without-exit 'echo hi\n' $'$ hi\n$ ' 'java.util.NoSuchElementException: No line found' 1

if [ "$fails" -eq 0 ]; then echo "ALL PASS"; else echo "$fails FAILED"; exit 1; fi
