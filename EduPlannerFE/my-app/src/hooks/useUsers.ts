import { useState, useEffect } from 'react';
import { UserControllerApi } from '../api/apis/UserControllerApi';
import { getApiConfig } from '../api/apiConfig';
import { UserDto } from '../api/models';
import { formatApiError } from '../utils';

interface UseUsersParams {
  role?: string;
  isActive?: boolean;
  searchQuery?: string;
}

interface UseUsersReturn {
  users: UserDto[];
  loading: boolean;
  error: string | null;
  refetch: () => Promise<void>;
}

export const useUsers = (params: UseUsersParams = {}): UseUsersReturn => {
  const [users, setUsers] = useState<UserDto[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  const fetchUsers = async () => {
    try {
      setLoading(true);
      setError(null);
      const api = new UserControllerApi(getApiConfig());
      const data = await api.getAllUsers(params);
      setUsers(data);
    } catch (err) {
      const errorMessage = formatApiError(err);
      setError(errorMessage);
      console.error('Error fetching users:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchUsers();
  }, [params.role, params.isActive, params.searchQuery]);

  return {
    users,
    loading,
    error,
    refetch: fetchUsers,
  };
};
