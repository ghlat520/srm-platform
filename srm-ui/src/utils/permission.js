import { useUserStore } from '@/store/user'

/**
 * v-permission="['supplier:create']"
 * Removes element from DOM if user lacks ALL listed permissions
 */
export const permissionDirective = {
  mounted(el, binding) {
    const perms = binding.value
    if (!Array.isArray(perms) || perms.length === 0) return

    const userStore = useUserStore()
    const hasAccess = perms.some(p => userStore.hasPermission(p))

    if (!hasAccess) {
      el.parentNode?.removeChild(el)
    }
  }
}

/**
 * Programmatic permission check
 */
export const hasPermission = (perms) => {
  const userStore = useUserStore()
  if (!Array.isArray(perms)) perms = [perms]
  return perms.some(p => userStore.hasPermission(p))
}
