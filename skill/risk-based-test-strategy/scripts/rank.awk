# Lite ranking: R01, R03, R06 (POSIX awk). Columns: module,impact,likelihood,tests,changes[,kinds]
BEGIN { header = 0; n = 0; found = 0 }
{
  sub(/\r$/, "")
  if ($0 ~ /^[ \t]*$/ || $0 ~ /^[ \t]*#/) next
  if (header == 0) { header = 1; next }
  nf = split($0, f, ",")
  for (i = 1; i <= nf; i++) { gsub(/^[ \t]+|[ \t]+$/, "", f[i]) }
  kinds = ""
  bad = 0
  if (nf == 6) {
    gsub(/[ \t]/, "", f[6])
    kinds = ";" tolower(f[6]) ";"
    k = split(tolower(f[6]), kk, ";")
    for (j = 1; j <= k; j++) {
      if (kk[j] != "" && kk[j] !~ /^(unit|contract|e2e|regression|error|boundary|lines)$/) bad = 1
    }
  }
  if (nf < 5 || nf > 6 || f[1] == "" || f[2] !~ /^[1-5]$/ || f[3] !~ /^[1-5]$/ || f[4] !~ /^[0-9]+$/ || f[5] !~ /^[0-9]+$/ || bad == 1) {
    print file ":" NR ": SK093-R06 incomplete or invalid row"
    found = 1
    next
  }
  n++
  name[n] = f[1]; score[n] = f[2] * f[3]; tests[n] = f[4] + 0; changes[n] = f[5] + 0
  if (f[2] >= 4 && tests[n] == 0) {
    print file ":" NR ": SK093-R01 impact " f[2] " module " f[1] " has no tests"
    found = 1
  }
  if (changes[n] >= 5 && index(kinds, ";regression;") == 0) {
    print file ":" NR ": SK093-R03 " f[1] " has " changes[n] " recent changes and no regression tests"
    found = 1
  }
}
END {
  if (header == 0) { print "empty input" > "/dev/stderr"; exit 2 }
  for (a = 2; a <= n; a++) {
    for (b = a; b > 1; b--) {
      p = b - 1
      if (score[b] > score[p] || (score[b] == score[p] && (changes[b] > changes[p] || (changes[b] == changes[p] && (tests[b] < tests[p] || (tests[b] == tests[p] && name[b] < name[p])))))) {
        t = name[b]; name[b] = name[p]; name[p] = t
        t = score[b]; score[b] = score[p]; score[p] = t
        t = tests[b]; tests[b] = tests[p]; tests[p] = t
        t = changes[b]; changes[b] = changes[p]; changes[p] = t
      } else break
    }
  }
  for (a = 1; a <= n; a++) print "rank:" a " " name[a] " score=" score[a] " tests=" tests[a] " changes=" changes[a]
  exit found
}
