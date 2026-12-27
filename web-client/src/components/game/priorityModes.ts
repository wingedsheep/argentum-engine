import type { PriorityModeValue } from '@/types/messages'

export const MODE_OPTIONS: { value: PriorityModeValue; label: string; hint: string }[] = [
  { value: 'auto', label: 'Auto', hint: 'Passes whenever you have nothing meaningful to do, and stops when you can respond.' },
  { value: 'stops', label: 'Stops', hint: "Also stops on every opponent spell and ability, and on combat damage — even when you can't respond." },
  { value: 'fullControl', label: 'Full Control', hint: 'You get every priority window and order your own triggers.' },
  { value: 'fast', label: 'Fast', hint: 'Passes even when you can respond. Set a stop before the spell or step you care about.' },
]
