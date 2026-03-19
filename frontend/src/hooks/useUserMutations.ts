import { useMutation, useQueryClient } from '@tanstack/react-query';
import { createUser, deleteUser } from '../api/users';
import type { UserRequest, UserResponse } from '../types/user';

export const useCreateUser = () => {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (request: UserRequest) => createUser(request),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['users'] });
    },
  });
};

export const useDeleteUser = () => {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: number) => deleteUser(id),
    onMutate: async (id) => {
      await queryClient.cancelQueries({ queryKey: ['users'] });
      const previousUsers = queryClient.getQueryData<UserResponse[]>(['users']);

      queryClient.setQueryData<UserResponse[]>(['users'], (old) =>
        old ? old.filter((u) => u.id !== id) : []
      );

      return { previousUsers };
    },
    onError: (_err, _id, context) => {
      queryClient.setQueryData(['users'], context?.previousUsers);
    },
    onSettled: () => {
      queryClient.invalidateQueries({ queryKey: ['users'] });
    },
  });
};

export const useUpdateUser = () => {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ id, request }: { id: number; request: UserRequest }) =>
      fetch(`/api/users/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(request),
      }).then((res) => {
        if (!res.ok) throw Object.assign(new Error('Failed to update user'), { status: res.status });
        return res.json() as Promise<UserResponse>;
      }),
    onMutate: async ({ id, request }) => {
      await queryClient.cancelQueries({ queryKey: ['users', id] }); // 1
      const previousUser = queryClient.getQueryData<UserResponse>(['users', id]); // 2

      queryClient.setQueryData<UserResponse>(['users', id], (old) =>
        old ? { ...old, ...request } : old
      ); // 3

      return { previousUser };
    },
    onError: (_err, { id }, context) => {
      queryClient.setQueryData(['users', id], context?.previousUser); // 4
    },
    onSettled: (_data, _err, { id }) => {
      queryClient.invalidateQueries({ queryKey: ['users', id] }); // 5
    },
  });
};
