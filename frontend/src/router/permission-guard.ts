export function canAccess(permission: string, granted: Set<string>): boolean {
  return granted.has('*') || granted.has(permission);
}
