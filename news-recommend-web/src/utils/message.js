import { ElMessage } from 'element-plus'

const defaultConfig = {
  duration: 2000,
  showClose: false,
  grouping: true
}

export const message = {
  success(msg, options = {}) {
    return ElMessage.success({ message: msg, ...defaultConfig, ...options })
  },
  error(msg, options = {}) {
    return ElMessage.error({ message: msg, ...defaultConfig, ...options })
  },
  warning(msg, options = {}) {
    return ElMessage.warning({ message: msg, ...defaultConfig, ...options })
  },
  info(msg, options = {}) {
    return ElMessage.info({ message: msg, ...defaultConfig, ...options })
  }
}

export default message
