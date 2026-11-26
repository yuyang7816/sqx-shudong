module.exports = {
  root: true,
  parser: 'babel-eslint',
  parserOptions: {
    sourceType: 'module'
  },
  env: {
    browser: true,
    node: true
  },
  extends: 'standard',
  plugins: [
    'html'
  ],
  rules: {
    'arrow-parens': 0,
    'generator-star-spacing': 0,
    'no-debugger': process.env.NODE_ENV === 'production' ? 2 : 0,
    // 历史业务代码兼容，避免 eslint-loader 阻断开发编译
    'eqeqeq': 0,
    'no-unused-vars': 0,
    'no-undef': 0,
    'no-dupe-keys': 0,
    'no-unreachable': 0,
    'no-unused-expressions': 0,
    'no-sequences': 0,
    'no-redeclare': 0,
    'no-constant-condition': 0,
    'no-cond-assign': 0,
    'one-var': 0,
    'handle-callback-err': 0,
    'import/first': 0,
    'standard/object-curly-even-spacing': 0,
    'indent': 0
  }
}
