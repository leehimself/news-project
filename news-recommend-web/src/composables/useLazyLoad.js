import { ref, onMounted, onUnmounted } from 'vue'

export function useLazyLoad(options = {}) {
  const isVisible = ref(false)
  const elementRef = ref(null)
  let observer = null

  onMounted(() => {
    if (!elementRef.value) return
    observer = new IntersectionObserver(
      ([entry]) => {
        if (entry.isIntersecting) {
          isVisible.value = true
          observer.disconnect()
        }
      },
      { rootMargin: options.rootMargin || '50px', threshold: options.threshold || 0 }
    )
    observer.observe(elementRef.value)
  })

  onUnmounted(() => {
    if (observer) observer.disconnect()
  })

  return { isVisible, elementRef }
}
