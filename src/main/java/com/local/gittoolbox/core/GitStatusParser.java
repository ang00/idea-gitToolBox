package com.local.gittoolbox.core;

/**
 * Parses {@code git status --porcelain=v2 --branch}.
 */
public final class GitStatusParser {
    private GitStatusParser() {
    }

    public static GitStatusInfo parse(String output) {
        if (output == null || output.isEmpty()) {
            return GitStatusInfo.EMPTY;
        }
        String branch = "";
        String upstream = "";
        int ahead = 0;
        int behind = 0;
        int changed = 0;
        boolean detached = false;
        String oid = "";
        for (String line : output.split("\n")) {
            if (line.startsWith("# branch.oid ")) {
                oid = line.substring("# branch.oid ".length()).trim();
            } else if (line.startsWith("# branch.head ")) {
                String head = line.substring("# branch.head ".length()).trim();
                if ("(detached)".equals(head)) {
                    detached = true;
                } else {
                    branch = head;
                }
            } else if (line.startsWith("# branch.upstream ")) {
                upstream = line.substring("# branch.upstream ".length()).trim();
            } else if (line.startsWith("# branch.ab ")) {
                String ab = line.substring("# branch.ab ".length()).trim();
                for (String token : ab.split(" ")) {
                    if (token.startsWith("+")) {
                        ahead = parseInt(token.substring(1));
                    } else if (token.startsWith("-")) {
                        behind = parseInt(token.substring(1));
                    }
                }
            } else if (!line.startsWith("#") && !line.isEmpty()) {
                changed++;
            }
        }
        if (detached && branch.isEmpty()) {
            branch = oid.length() > 8 ? oid.substring(0, 8) : oid;
        }
        return new GitStatusInfo(branch, upstream, ahead, behind, changed, detached);
    }

    public static GitStatusInfo parseOrEmpty(GitExecutor.Result result) {
        if (result == null || !result.isSuccess()) {
            return GitStatusInfo.EMPTY;
        }
        return parse(result.stdout());
    }

    private static int parseInt(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
