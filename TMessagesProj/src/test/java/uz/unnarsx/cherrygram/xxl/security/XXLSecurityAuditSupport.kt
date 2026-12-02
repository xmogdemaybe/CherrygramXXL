package uz.unnarsx.cherrygram.xxl.security

import java.io.File

internal object XXLSecurityAuditSupport {

    fun resolveRepoRoot(): File {
        var dir: File? = File(".").absoluteFile
        while (dir != null) {
            if (File(dir, "settings.gradle").isFile && File(dir, "TMessagesProj").isDirectory) {
                return dir
            }
            dir = dir.parentFile
        }
        error("Не найден корень репозитория (settings.gradle + TMessagesProj)")
    }

    fun stripComments(source: String, isKotlin: Boolean): String {
        val out = StringBuilder(source.length)
        val n = source.length
        var i = 0

        while (i < n) {
            val ch = source[i]

            if (isKotlin && ch == '"' && i + 2 < n && source[i + 1] == '"' && source[i + 2] == '"') {
                out.append("\"\"\"")
                i += 3
                while (i < n) {
                    if (source[i] == '"' && i + 2 < n && source[i + 1] == '"' && source[i + 2] == '"') {
                        out.append("\"\"\"")
                        i += 3
                        break
                    }
                    out.append(source[i])
                    i++
                }
                continue
            }

            if (ch == '"' || ch == '\'') {
                val quote = ch
                out.append(quote)
                i++
                while (i < n) {
                    val c = source[i]
                    out.append(c)
                    i++
                    if (c == '\\' && i < n) {
                        out.append(source[i])
                        i++
                    } else if (c == quote) {
                        break
                    }
                }
                continue
            }

            if (ch == '/' && i + 1 < n && source[i + 1] == '/') {
                i += 2
                while (i < n && source[i] != '\n') {
                    i++
                }
                continue
            }

            if (ch == '/' && i + 1 < n && source[i + 1] == '*') {
                i += 2
                var depth = 1
                while (i < n && depth > 0) {
                    if (isKotlin && source[i] == '/' && i + 1 < n && source[i + 1] == '*') {
                        depth++
                        i += 2
                    } else if (source[i] == '*' && i + 1 < n && source[i + 1] == '/') {
                        depth--
                        i += 2
                    } else {
                        i++
                    }
                }
                out.append(' ')
                continue
            }

            out.append(ch)
            i++
        }

        return out.toString()
    }

    fun extractMethodBody(strippedSource: String, declarationAnchor: String, isKotlin: Boolean): String {
        val firstIdx = strippedSource.indexOf(declarationAnchor)
        if (firstIdx < 0) {
            throw AssertionError("Якорь объявления '$declarationAnchor' не найден")
        }
        val secondIdx = strippedSource.indexOf(declarationAnchor, firstIdx + 1)
        if (secondIdx >= 0) {
            throw AssertionError("Якорь объявления '$declarationAnchor' встречается более одного раза")
        }

        val n = strippedSource.length
        var i = firstIdx + declarationAnchor.length
        var openBraceIdx = -1

        while (i < n) {
            val ch = strippedSource[i]
            if (isKotlin && ch == '"' && i + 2 < n && strippedSource[i + 1] == '"' && strippedSource[i + 2] == '"') {
                i += 3
                while (i < n) {
                    if (strippedSource[i] == '"' && i + 2 < n && strippedSource[i + 1] == '"' && strippedSource[i + 2] == '"') {
                        i += 3
                        break
                    }
                    i++
                }
                continue
            }
            if (ch == '"' || ch == '\'') {
                i = skipQuotedLiteral(strippedSource, i, ch)
                continue
            }
            if (ch == '{') {
                openBraceIdx = i
                break
            }
            i++
        }

        if (openBraceIdx < 0) {
            throw AssertionError("Открывающая '{' не найдена после '$declarationAnchor'")
        }

        var depth = 1
        i = openBraceIdx + 1
        while (i < n) {
            val ch = strippedSource[i]
            if (isKotlin && ch == '"' && i + 2 < n && strippedSource[i + 1] == '"' && strippedSource[i + 2] == '"') {
                i += 3
                while (i < n) {
                    if (strippedSource[i] == '"' && i + 2 < n && strippedSource[i + 1] == '"' && strippedSource[i + 2] == '"') {
                        i += 3
                        break
                    }
                    i++
                }
                continue
            }
            if (ch == '"' || ch == '\'') {
                i = skipQuotedLiteral(strippedSource, i, ch)
                continue
            }
            if (ch == '{') {
                depth++
            } else if (ch == '}') {
                depth--
                if (depth == 0) {
                    return strippedSource.substring(openBraceIdx + 1, i)
                }
            }
            i++
        }

        throw AssertionError("Закрывающая '}' не найдена для '$declarationAnchor'")
    }

    private fun skipQuotedLiteral(source: String, startIndex: Int, quote: Char): Int {
        val n = source.length
        var i = startIndex + 1
        while (i < n) {
            val c = source[i]
            i++
            if (c == '\\' && i < n) {
                i++
            } else if (c == quote) {
                break
            }
        }
        return i
    }
}
