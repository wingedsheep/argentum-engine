/** "0 of 2", "1 of 1–3", "2 of up to 3": picks made against what the prompt allows. */
export function progressLabel(selected: number, min: number, max: number): string {
  if (min === max) return `${selected} of ${max}`
  if (min === 0) return `${selected} of up to ${max}`
  return `${selected} of ${min}–${max}`
}

/**
 * The button that goes on with nothing picked. When the prompt says where unpicked cards go, the
 * button says it too ("Put all on top"), so the player isn't left working out what "none" means.
 */
export function noPicksLabel(
  declineLabel: string | null | undefined,
  remainderLabel: string | null | undefined,
  options: number,
): string {
  if (declineLabel) return declineLabel
  if (!remainderLabel) return 'Select None'
  if (options === 1) return remainderLabel
  const destination = /^(Put|Leave|Keep) ((?:on|onto|in|into|back) .*)$/.exec(remainderLabel)
  return destination ? `${destination[1]} all ${destination[2]}` : `All: ${remainderLabel}`
}

/**
 * A target description ("target creature card") reads as what to choose. Leave a complete
 * instruction intact. Cost prompts are already instructions and bypass this formatter.
 */
export function choiceHeading(description: string): string {
  const first = description.charAt(0)
  return first !== first.toLowerCase() ? description : `Choose ${description}`
}
