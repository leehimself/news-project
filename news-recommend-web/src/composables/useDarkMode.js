import { ref, onMounted } from 'vue'

const STORAGE_KEY = 'dark-mode'

export function useDarkMode() {
  const isDark = ref(false)

  const apply = (dark) => {
    isDark.value = dark
    document.documentElement.setAttribute('data-theme', dark ? 'dark' : 'light')
    localStorage.setItem(STORAGE_KEY, dark ? '1' : '0')
  }

  const toggle = () => {
    apply(!isDark.value)
  }

  onMounted(() => {
    const stored = localStorage.getItem(STORAGE_KEY)
    if (stored !== null) {
      apply(stored === '1')
    } else {
      apply(window.matchMedia('(prefers-color-scheme: dark)').matches)
    }
  })

  return { isDark, toggle }
}
