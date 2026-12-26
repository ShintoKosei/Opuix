/* SPDX-License-Identifier: Apache-2.0
 *
 * Minimal native macOS arm64 Mach-O launcher for Opuix Gallery.
 * Resolves its own bundle Contents directory via _NSGetExecutablePath + realpath
 * and execv()s the embedded jlink runtime directly without a shell wrapper.
 */

#include <limits.h>
#include <mach-o/dyld.h>
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>

static int resolve_contents_dir(char *out, size_t out_size) {
    uint32_t raw_size = PATH_MAX;
    char *raw = (char *)malloc(raw_size);
    if (!raw) {
        return -1;
    }
    if (_NSGetExecutablePath(raw, &raw_size) != 0) {
        char *grown = (char *)realloc(raw, raw_size);
        if (!grown) {
            free(raw);
            return -1;
        }
        raw = grown;
        if (_NSGetExecutablePath(raw, &raw_size) != 0) {
            free(raw);
            return -1;
        }
    }

    char resolved[PATH_MAX];
    if (!realpath(raw, resolved)) {
        free(raw);
        return -1;
    }
    free(raw);

    /* Strip "/<executable>" -> "<App.app>/Contents/MacOS" */
    char *slash = strrchr(resolved, '/');
    if (!slash) {
        return -1;
    }
    *slash = '\0';

    /* Strip "/MacOS" -> "<App.app>/Contents" */
    slash = strrchr(resolved, '/');
    if (!slash) {
        return -1;
    }
    *slash = '\0';

    if (strlen(resolved) + 1 > out_size) {
        return -1;
    }
    strcpy(out, resolved);
    return 0;
}

int main(int argc, char *argv[]) {
    char contents_dir[PATH_MAX];
    if (resolve_contents_dir(contents_dir, sizeof(contents_dir)) != 0) {
        fprintf(stderr, "OpuixGallery: failed to resolve bundle Contents path\n");
        return 127;
    }

    char cwd[PATH_MAX];
    if (!getcwd(cwd, sizeof(cwd)) || strcmp(cwd, "/") == 0) {
        const char *home = getenv("HOME");
        if (home && home[0] != '\0') {
            (void)chdir(home);
        }
    }

    char java_bin[PATH_MAX];
    char icon_arg[PATH_MAX + 32];
    char classpath[PATH_MAX];

    int n1 = snprintf(java_bin, sizeof(java_bin), "%s/runtime/Contents/Home/bin/java", contents_dir);
    int n2 = snprintf(icon_arg, sizeof(icon_arg), "-Xdock:icon=%s/Resources/OpuixGallery.icns", contents_dir);
    int n3 = snprintf(classpath, sizeof(classpath), "%s/app/*", contents_dir);
    if (n1 < 0 || (size_t)n1 >= sizeof(java_bin) ||
        n2 < 0 || (size_t)n2 >= sizeof(icon_arg) ||
        n3 < 0 || (size_t)n3 >= sizeof(classpath)) {
        fprintf(stderr, "OpuixGallery: bundle path exceeds buffer limit\n");
        return 127;
    }

    const int base_count = 11;
    size_t total = (size_t)base_count + (size_t)(argc > 1 ? argc - 1 : 0) + 1;
    char **exec_argv = (char **)calloc(total, sizeof(char *));
    if (!exec_argv) {
        fprintf(stderr, "OpuixGallery: out of memory\n");
        return 127;
    }

    int idx = 0;
    exec_argv[idx++] = java_bin;
    exec_argv[idx++] = (char *)"-Xdock:name=Opuix Gallery";
    exec_argv[idx++] = icon_arg;
    exec_argv[idx++] = (char *)"-Dapple.awt.application.name=Opuix Gallery";
    exec_argv[idx++] = (char *)"-Dapple.awt.application.appearance=system";
    exec_argv[idx++] = (char *)"-Dskiko.rendering.macos.metalSynchronousLiveResize=true";
    exec_argv[idx++] = (char *)"-Dcompose.application.configure.swing.globals=true";
    exec_argv[idx++] = (char *)"--enable-native-access=ALL-UNNAMED";
    exec_argv[idx++] = (char *)"-cp";
    exec_argv[idx++] = classpath;
    exec_argv[idx++] = (char *)"com.nl8526.opuix.gallery.MainKt";
    for (int i = 1; i < argc; ++i) {
        exec_argv[idx++] = argv[i];
    }
    exec_argv[idx] = NULL;

    execv(java_bin, exec_argv);
    perror("OpuixGallery: execv(java) failed");
    free(exec_argv);
    return 127;
}
