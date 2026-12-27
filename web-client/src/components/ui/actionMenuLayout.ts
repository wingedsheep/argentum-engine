/** Leave room for the action list and its fixed Cancel row even with a single cast option. */
export function actionMenuLayout(width: number, height: number, rows: number) {
  if (width >= 480 && height <= 560) return 'beside'
  if (rows >= 4) return width >= 640 ? 'beside' : 'compact'
  return 'above'
}
