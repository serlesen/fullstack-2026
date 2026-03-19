import { useState, useEffect } from 'react';
import type { UserResponse, UserRequest } from '../types/user';
import { getUsers, createUser, deleteUser } from '../api/users';

export function UserList() {
  const [users, setUsers] = useState<UserResponse[]>([]);
  const [form, setForm] = useState<UserRequest>({ name: '', email: '' });
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    getUsers().then(setUsers).catch(() => setError('Failed to load users'));
  }, []);

  async function handleCreate(e: React.FormEvent) {
    e.preventDefault();
    try {
      const created = await createUser(form);
      setUsers([...users, created]);
      setForm({ name: '', email: '' });
    } catch {
      setError('Failed to create user');
    }
  }

  async function handleDelete(id: number) {
    try {
      await deleteUser(id);
      setUsers(users.filter((u) => u.id !== id));
    } catch {
      setError('Failed to delete user');
    }
  }

  return (
    <section>
      <h2>Users</h2>
      {error && <p style={{ color: 'red' }}>{error}</p>}

      <form onSubmit={handleCreate} style={{ marginBottom: '1rem' }}>
        <input
          placeholder="Name"
          value={form.name}
          onChange={(e) => setForm({ ...form, name: e.target.value })}
          required
        />
        <input
          placeholder="Email"
          type="email"
          value={form.email}
          onChange={(e) => setForm({ ...form, email: e.target.value })}
          required
        />
        <button type="submit">Add User</button>
      </form>

      <ul>
        {users.map((user) => (
          <li key={user.id}>
            <strong>{user.name}</strong> — {user.email}
            <span style={{ color: '#888', marginLeft: '0.5rem' }}>
              (joined {new Date(user.joinedAt).toLocaleDateString()})
            </span>
            <button onClick={() => handleDelete(user.id)} style={{ marginLeft: '1rem' }}>
              Delete
            </button>
          </li>
        ))}
      </ul>
    </section>
  );
}
