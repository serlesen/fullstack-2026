import { useQuery } from '@tanstack/react-query';
import { getUsers, getUserById } from '../api/users';

export const useUsers = () => {
  return useQuery({
    queryKey: ['users'],
    queryFn: getUsers,
    staleTime: 1000 * 60 * 5,
  });
};

export const useUser = (id: number) => {
  return useQuery({
    queryKey: ['users', id],
    queryFn: () => getUserById(id),
    staleTime: 1000 * 60 * 5,
  });
};
