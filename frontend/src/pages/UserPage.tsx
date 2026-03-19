import { useQueryClient } from '@tanstack/react-query';
import { useUser } from '../hooks/useUsers';
import type { UserResponse } from '../types/user';

interface UserPageProps {
  userId: number;
  serverUserData?: UserResponse;
}

export const UserPage = ({ userId, serverUserData }: UserPageProps) => {
  const queryClient = useQueryClient();

  // Prefill the cache with SSR/initial payload — eliminates the loading spinner
  if (serverUserData) {
    queryClient.setQueryData(['users', userId], serverUserData);
  }

  const { data: user, isLoading, isError } = useUser(userId);

  if (isLoading) return <p>Loading...</p>;
  if (isError || !user) return <p>User not found.</p>;

  return (
    <div>
      <h2>{user.name}</h2>
      <p>{user.email}</p>
      <p>Joined: {new Date(user.joinedAt).toLocaleDateString()}</p>
    </div>
  );
};
