import type { ItemRequest, ItemResponse } from '../types/item';

export async function getItems(): Promise<ItemResponse[]> {
  const res = await fetch('/api/items');
  if (!res.ok) throw new Error('Failed to fetch items');
  return res.json();
}

export async function getItemsByUser(userId: number): Promise<ItemResponse[]> {
  const res = await fetch(`/api/items/user/${userId}`);
  if (!res.ok) throw new Error('Failed to fetch items for user');
  return res.json();
}

export async function createItem(request: ItemRequest): Promise<ItemResponse> {
  const res = await fetch('/api/items', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(request),
  });
  if (!res.ok) throw new Error('Failed to create item');
  return res.json();
}

export async function deleteItem(id: number): Promise<void> {
  const res = await fetch(`/api/items/${id}`, { method: 'DELETE' });
  if (!res.ok) throw new Error('Failed to delete item');
}
