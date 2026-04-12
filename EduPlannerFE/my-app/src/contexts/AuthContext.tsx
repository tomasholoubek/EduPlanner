import React, { createContext, useContext, useState, useEffect, ReactNode } from 'react';
import { AuthenticationApi, ProfileControllerApi } from '../api/apis';
import { UserDto } from '../api/models';
import { Configuration } from '../api/runtime';
import { API_BASE_URL, getApiConfig } from '../api/apiConfig';
import { t } from '../utils';

export interface User {
  id: string;
  username: string;
  email: string;
  name: string;
  phone?: string;
  roles: string[];
  isActive: boolean;
}

interface AuthContextType {
  user: User | null;
  isAuthenticated: boolean;
  login: (username: string, password: string) => Promise<void>;
  logout: () => void;
  refreshUser: () => Promise<void>;
  isLoading: boolean;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within AuthProvider');
  }
  return context;
};

interface AuthProviderProps {
  children: ReactNode;
}

const mapUserDtoToUser = (dto: UserDto): User => ({
  id: dto.id || '',
  username: dto.username || '',
  email: dto.email || '',
  name: dto.name || '',
  phone: dto.phone,
  roles: dto.roles ? Array.from(dto.roles) : [],
  isActive: dto.isActive || false,
});

export const AuthProvider: React.FC<AuthProviderProps> = ({ children }) => {
  const [user, setUser] = useState<User | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    // Check for existing token and load user
    const loadUser = async () => {
      const token = localStorage.getItem('accessToken');
      if (token) {
        try {
          const profileApi = new ProfileControllerApi(getApiConfig());
          const userDto = await profileApi.getProfile();
          setUser(mapUserDtoToUser(userDto));
        } catch (error) {
          console.error('Failed to load user:', error);
          // Token is invalid, clear it
          localStorage.removeItem('accessToken');
          localStorage.removeItem('refreshToken');
        }
      }
      setIsLoading(false);
    };

    loadUser();
  }, []);

  const login = async (username: string, password: string) => {
    try {
      const authApi = new AuthenticationApi(
        new Configuration({
          basePath: API_BASE_URL,
        })
      );

      const response = await authApi.login({
        loginRequestDto: {
          username,
          password,
        },
      });

      if (!response.token || !response.user) {
        throw new Error('Invalid response from server');
      }

      // ulozeni tokenu
      localStorage.setItem('accessToken', response.token);
      if (response.refreshToken) {
        localStorage.setItem('refreshToken', response.refreshToken);
      }

      // Set user
      setUser(mapUserDtoToUser(response.user));
    } catch (error: any) {
      console.error('Login failed:', error);
      // Clear any stored tokens
      localStorage.removeItem('accessToken');
      localStorage.removeItem('refreshToken');

      // Parse error message
      const status = error.response?.status ?? error.status;
      if (status === 401 || status === 403) {
        throw new Error(t('errors.auth.INVALID_CREDENTIALS'));
      } else if (error.message) {
        throw new Error(error.message);
      } else {
        throw new Error(t('errors.auth.LOGIN_FAILED'));
      }
    }
  };

  const refreshUser = async () => {
    try {
      const profileApi = new ProfileControllerApi(getApiConfig());
      const userDto = await profileApi.getProfile();
      setUser(mapUserDtoToUser(userDto));
    } catch (error) {
      console.error('Failed to refresh user:', error);
    }
  };

  const logout = () => {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    setUser(null);
    // Redirect to login page will be handled by router
  };

  const value = {
    user,
    isAuthenticated: !!user,
    login,
    logout,
    refreshUser,
    isLoading,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};
