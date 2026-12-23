const log = require('electron-log');
const path = require('path');

// Configure file transport with rotation
log.transports.file.resolvePathFn = () =>
  path.join(log.transports.file.getFile().path.replace('log.log', 'ahmyth.log'));

log.transports.file.maxSize = 5 * 1024 * 1024; // 5 MB, then rotate
log.transports.file.format = '[{y}-{m}-{d} {h}:{i}:{s}] [{level}] [{process}] {text}';

// Separate error log
log.transports.file.level = 'info';
log.transports.console.level = 'debug';

// Expose a wrapper that includes file & function names
function createLogger(file, func) {
  return {
    debug: (msg, ...args) => log.debug(`[${file}] [${func}] ${msg}`, ...args),
    info: (msg, ...args) => log.info(`[${file}] [${func}] ${msg}`, ...args),
    warn: (msg, ...args) => log.warn(`[${file}] [${func}] ${msg}`, ...args),
    error: (msg, ...args) => log.error(`[${file}] [${func}] ${msg}`, ...args),
    critical: (msg, ...args) => log.error(`[CRITICAL] [${file}] [${func}] ${msg}`, ...args)
  };
}

module.exports = { createLogger, log };