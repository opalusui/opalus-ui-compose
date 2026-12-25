// Workaround for Safari / WebKit JIT tail-call bug (WebKit #329421 / Compose CMP-10986).
// Rewrites Skiko's strict-mode arrow tail-call wrappers:
//   export let Foo = (...a) => (Foo = loadedWasm._["Foo"])(...a)
// into a non-tail-call try/catch block that Terser will not strip away in production builds.
module.exports = function skikoNoTailCallLoader(source) {
  const pattern =
    /export let ([A-Za-z0-9_$]+) = \(\.\.\.a\) => \(\1 = loadedWasm\._\["\1"\]\)\(\.\.\.a\)/g;

  let count = 0;
  const transformed = source.replace(pattern, (_match, name) => {
    count += 1;
    return `export let ${name} = (...a) => { try { return (${name} = loadedWasm._["${name}"])(...a); } catch (e) { globalThis.__skikoLastError = e; throw e; } }`;
  });

  if (count === 0) {
    throw new Error(
      "[skiko-no-tail-call-loader] Expected Skiko tail-call wrappers in skiko.mjs, but matched 0 entries."
    );
  }

  return transformed;
};
