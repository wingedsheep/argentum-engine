/** The pauses between one portrait and the next, slowing down as the light settles. */
export function hopsToStarter(starter: number, seats: number): { seat: number; at: number }[] {
  const count = Math.max(1, Math.round(9 / seats)) * seats
  let at = 0
  return Array.from({ length: count + 1 }, (_, i) => {
    const hop = { seat: (((starter - count + i) % seats) + seats) % seats, at }
    at += 55 + 190 * (i / count) ** 2
    return hop
  })
}
