import { useState, useEffect } from 'react';
import type { ItemResponse, ItemRequest } from '../types/item';
import { getItems, createItem, deleteItem } from '../api/items';

export function ItemList() {
  const [items, setItems] = useState<ItemResponse[]>([]);
  const [form, setForm] = useState<ItemRequest>({ name: '', description: '', price: 0, userId: 1 });
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    getItems().then(setItems).catch(() => setError('Failed to load items'));
  }, []);

  async function handleCreate(e: React.FormEvent) {
    e.preventDefault();
    try {
      const created = await createItem(form);
      setItems([...items, created]);
      setForm({ name: '', description: '', price: 0, userId: 1 });
    } catch {
      setError('Failed to create item');
    }
  }

  async function handleDelete(id: number) {
    try {
      await deleteItem(id);
      setItems(items.filter((i) => i.id !== id));
    } catch {
      setError('Failed to delete item');
    }
  }

  return (
    <section>
      <h2>Items</h2>
      {error && <p style={{ color: 'red' }}>{error}</p>}

      <form onSubmit={handleCreate} style={{ marginBottom: '1rem' }}>
        <input
          placeholder="Name"
          value={form.name}
          onChange={(e) => setForm({ ...form, name: e.target.value })}
          required
        />
        <input
          placeholder="Description"
          value={form.description}
          onChange={(e) => setForm({ ...form, description: e.target.value })}
        />
        <input
          placeholder="Price"
          type="number"
          min="0.01"
          step="0.01"
          value={form.price}
          onChange={(e) => setForm({ ...form, price: parseFloat(e.target.value) })}
          required
        />
        <input
          placeholder="User ID"
          type="number"
          min="1"
          value={form.userId}
          onChange={(e) => setForm({ ...form, userId: parseInt(e.target.value) })}
          required
        />
        <button type="submit">Add Item</button>
      </form>

      <ul>
        {items.map((item) => (
          <li key={item.id}>
            <strong>{item.name}</strong> — ${item.price.toFixed(2)}
            {item.description && <span style={{ color: '#888' }}> ({item.description})</span>}
            <button onClick={() => handleDelete(item.id)} style={{ marginLeft: '1rem' }}>
              Delete
            </button>
          </li>
        ))}
      </ul>
    </section>
  );
}
