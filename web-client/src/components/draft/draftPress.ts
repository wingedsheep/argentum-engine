/**
 * A held pack card opens inspection. Pointer capture keeps the subsequent release
 * on the card, so its compatibility click must not toggle the pick underneath.
 */
export function draftPress() {
  let timer: ReturnType<typeof setTimeout> | undefined
  let start: { x: number; y: number } | undefined
  let suppressClick = false

  function end() {
    clearTimeout(timer)
    start = undefined
  }

  function cancel() {
    end()
    suppressClick = true
  }

  return {
    begin(x: number, y: number, inspect: () => void) {
      end()
      suppressClick = false
      start = { x, y }
      timer = setTimeout(() => {
        cancel()
        inspect()
      }, 400)
    },
    move(x: number, y: number) {
      if (start && Math.hypot(x - start.x, y - start.y) > 8) cancel()
    },
    end,
    cancel,
    allowClick() {
      const allowed = !suppressClick
      suppressClick = false
      return allowed
    },
  }
}
