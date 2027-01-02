/** The station level a permanent with this much charge is working towards; null past the last one. */
export const nextStationLevel = (levels: readonly number[] | undefined, charge: number): number | null =>
  levels?.find((level) => level > charge) ?? null
