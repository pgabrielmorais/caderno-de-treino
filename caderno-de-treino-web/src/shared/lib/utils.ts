import { clsx, type ClassValue } from 'clsx'
import { twMerge } from 'tailwind-merge'

/**
 * Junta classes do Tailwind, ignorando valores vazios e resolvendo conflitos
 * (cn('p-2', 'p-4') === 'p-4'). Mesmo utilitário que o shadcn/ui usa.
 */
export function cn(...classes: ClassValue[]) {
  return twMerge(clsx(classes))
}
