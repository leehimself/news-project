import { gsap } from 'gsap'
import { ScrollTrigger } from 'gsap/ScrollTrigger'
import { onMounted, onUnmounted } from 'vue'

gsap.registerPlugin(ScrollTrigger)

export function useFadeUp(elementRef, options = {}) {
  let trigger = null
  onMounted(() => {
    if (!elementRef.value) return
    gsap.set(elementRef.value, { opacity: 0, y: options.y || 30 })
    trigger = ScrollTrigger.create({
      trigger: elementRef.value,
      start: options.start || 'top 85%',
      once: true,
      onEnter: () => {
        gsap.to(elementRef.value, {
          opacity: 1,
          y: 0,
          duration: options.duration || 0.8,
          ease: options.ease || 'power3.out',
          delay: options.delay || 0,
        })
      },
    })
  })
  onUnmounted(() => {
    if (trigger) trigger.kill()
  })
}

export function useStagger(containerRef, childSelector, options = {}) {
  let trigger = null
  onMounted(() => {
    if (!containerRef.value) return
    const children = containerRef.value.querySelectorAll(childSelector)
    if (!children.length) return
    gsap.set(children, { opacity: 0, y: options.y || 40 })
    trigger = ScrollTrigger.create({
      trigger: containerRef.value,
      start: options.start || 'top 80%',
      once: true,
      onEnter: () => {
        gsap.to(children, {
          opacity: 1,
          y: 0,
          duration: options.duration || 0.7,
          ease: options.ease || 'power3.out',
          stagger: options.stagger || 0.1,
        })
      },
    })
  })
  onUnmounted(() => {
    if (trigger) trigger.kill()
  })
}

export function useParallax(elementRef, speed = 0.5) {
  let trigger = null
  onMounted(() => {
    if (!elementRef.value) return
    trigger = ScrollTrigger.create({
      trigger: elementRef.value,
      start: 'top bottom',
      end: 'bottom top',
      scrub: true,
      onUpdate: (self) => {
        gsap.set(elementRef.value, { y: self.progress * 100 * speed })
      },
    })
  })
  onUnmounted(() => {
    if (trigger) trigger.kill()
  })
}
