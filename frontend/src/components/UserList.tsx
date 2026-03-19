import { useState } from 'react';
import type { UserRequest } from '../types/user';
import { useUsers } from '../hooks/useUsers';
import { useCreateUser, useDeleteUser } from '../hooks/useUserMutations';

export function UserList() {
  const [form, setForm] = useState<UserRequest>({ name: '', email: '' });

  const { data: users = [], isLoading, isError } = useUsers();
  const createUser = useCreateUser();
  const deleteUser = useDeleteUser();

  function handleCreate(e: React.FormEvent) {
    e.preventDefault();
    createUser.mutate(form, {
      onSuccess: () => setForm({ name: '', email: '' }),
    });
  }

  return (
    <section>
      <h2>Users</h2>
      {isError && <p style={{ color: 'red' }}>Failed to load users</p>}
      {createUser.isError && <p style={{ color: 'red' }}>Failed to create user</p>}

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
        <button type="submit" disabled={createUser.isPending}>
          {createUser.isPending ? 'Adding...' : 'Add User'}
        </button>
      </form>

      {isLoading ? (
        <p>Loading...</p>
      ) : (
        <ul>
          {users.map((user) => (
            <li key={user.id}>
              <strong>{user.name}</strong> — {user.email}
              <span style={{ color: '#888', marginLeft: '0.5rem' }}>
                (joined {new Date(user.joinedAt).toLocaleDateString()})
              </span>
              <button
                onClick={() => deleteUser.mutate(user.id)}
                style={{ marginLeft: '1rem' }}
              >
                Delete
              </button>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
