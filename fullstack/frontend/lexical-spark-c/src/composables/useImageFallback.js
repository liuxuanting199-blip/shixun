import { ref } from 'vue'

// Fallback images for different contexts
const FALLBACKS = {
  story: '/story-placeholder.svg',
  avatar: '/avatar-placeholder.svg',
  book: '/story-placeholder.svg',
  generic: '/story-placeholder.svg',
}

/**
 * Use this in any component for safe image display with fallbacks.
 * Returns a bound src and an onError handler to attach to img @error.
 *
 * Usage:
 *   const { src, onImgError } = useImageFallback(story.coverImageUrl, 'story')
 *   <img :src="src" @error="onImgError" />
 *
 * Or use the directive-style:
 *   v-img-error:[type]
 */
export function useImageFallback(initialSrc, type = 'generic') {
  const src = ref(initialSrc || FALLBACKS[type] || FALLBACKS.generic)

  const onImgError = (e) => {
    const img = e.target
    img.src = FALLBACKS[type] || FALLBACKS.generic
    img.removeEventListener('error', onImgError)
  }

  const setSrc = (newSrc) => {
    src.value = newSrc || FALLBACKS[type] || FALLBACKS.generic
  }

  return { src, onImgError, setSrc, fallbackUrl: FALLBACKS[type] || FALLBACKS.generic }
}

// Vue directive for convenient global usage
export const imgErrorDirective = {
  mounted(el, binding) {
    const fallback = FALLBACKS[binding.arg] || FALLBACKS.generic
    const handler = (e) => {
      e.target.src = fallback
      e.target.removeEventListener('error', handler)
    }
    el.addEventListener('error', handler)
    // If image already errored before listener attached
    if (el.complete && !el.naturalWidth) {
      el.src = fallback
    }
  },
}

export { FALLBACKS }
