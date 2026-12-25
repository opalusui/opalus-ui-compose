;(function () {
    const fs = require("fs");
    const path = require("path");

    // Walk upward from webpack's __dirname (<root>/build/wasm/packages/opalus-ui-docs)
    // to locate docs/webpack-loaders/skiko-no-tail-call-loader.cjs reliably on both local and CI.
    let dir = __dirname;
    let loaderPath = null;
    for (let i = 0; i < 8; i++) {
        const candidate = path.join(dir, "docs", "webpack-loaders", "skiko-no-tail-call-loader.cjs");
        if (fs.existsSync(candidate)) {
            loaderPath = candidate;
            break;
        }
        const parent = path.dirname(dir);
        if (parent === dir) break;
        dir = parent;
    }

    if (!loaderPath) {
        throw new Error(
            "[skiko-no-tail-call] Could not locate docs/webpack-loaders/skiko-no-tail-call-loader.cjs from " + __dirname
        );
    }

    config.module = config.module || {};
    config.module.rules = config.module.rules || [];
    config.module.rules.push({
        test: /skiko\.mjs$/,
        use: [loaderPath],
    });
})();
