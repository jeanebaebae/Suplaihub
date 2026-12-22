import { supabase } from "../config/db.js";
import { hashPassword, type UserRole } from "../utils/auth.js";

export interface UserEntity {
    id: string;
    email: string;
    password_hash: string;
    full_name: string;
    phone?: string | null;
    address?: string | null;
    avatar_url?: string | null;
    role: UserRole;
    created_at?: string;
    updated_at?: string;
}

export interface SupplierEntity {
    id: string;
    user_id: string;
    company_name: string;
    description?: string | null;
    category_id?: string | null;
}

export const findUserByEmail = async (email: string): Promise<UserEntity | null> => {
    const { data, error } = await supabase
        .from('users')
        .select('*')
        .eq('email', email)
        .single();

    if (error || !data) return null;
    return data as UserEntity;
};

export const findUserById = async (userId: string): Promise<Omit<UserEntity, 'password_hash'> | null> => {
    const { data, error } = await supabase
        .from('users')
        .select('id, email, full_name, phone, address, avatar_url, role, created_at')
        .eq('id', userId)
        .single();

    if (error) {
        if (error.message.includes('avatar_url')) {
            const fallback = await supabase
                .from('users')
                .select('id, email, full_name, phone, address, role, created_at')
                .eq('id', userId)
                .single();
            if (fallback.error || !fallback.data) return null;
            return fallback.data;
        }
        return null;
    }
    if (!data) return null;
    return data;
};

export const createUser = async (userData: {
    email: string;
    password_hash: string;
    full_name: string;
    role: UserRole;
    address?: string | null;
}): Promise<UserEntity> => {
    const { data, error } = await supabase
        .from('users')
        .insert({
            email: userData.email,
            password_hash: userData.password_hash,
            full_name: userData.full_name,
            role: userData.role,
            address: userData.address ?? null,
        })
        .select('id, email, full_name, address, role')
        .single();

    if (error || !data) {
        throw new Error(error?.message || 'Gagal membuat akun');
    }

    return data as UserEntity;
};

export const createSupplier = async (supplierData: {
    user_id: string;
    company_name: string;
    description?: string | null;
}): Promise<SupplierEntity> => {
    const { data, error } = await supabase
        .from('suppliers')
        .insert({
            user_id: supplierData.user_id,
            company_name: supplierData.company_name,
            description: supplierData.description || null,
        })
        .select('*')
        .single();

    if (error || !data) {
        throw new Error(error?.message || 'Gagal membuat profil supplier');
    }
    return data as SupplierEntity;
};

export const updateUserProfile = async (
    userId: string,
    updateData: { full_name?: string; address?: string | null; avatar_url?: string | null }
) => {
    const payload: { full_name?: string; address?: string | null; avatar_url?: string | null } = {};
    if (updateData.full_name !== undefined) {
        payload.full_name = updateData.full_name;
    }
    if (updateData.address !== undefined) {
        payload.address = updateData.address;
    }
    if (updateData.avatar_url !== undefined) {
        payload.avatar_url = updateData.avatar_url;
    }

    const { data, error } = await supabase
        .from('users')
        .update(payload)
        .eq('id', userId)
        .select('id, email, full_name, phone, address, avatar_url, role, created_at')
        .single();

    if (error) {
        if (updateData.avatar_url === undefined && error.message.includes('avatar_url')) {
            const fallback = await supabase
                .from('users')
                .update(payload)
                .eq('id', userId)
                .select('id, email, full_name, phone, address, role, created_at')
                .single();
            if (fallback.error) throw new Error(fallback.error.message);
            return fallback.data;
        }
        throw new Error(error.message);
    }
    return data;
};

export const updateSupplierProfile = async (
    userId: string,
    updateData: { company_name?: string; description?: string }
) => {
    const { data, error } = await supabase
        .from('suppliers')
        .update(updateData)
        .eq('user_id', userId)
        .select('*')
        .single();

    if (error) throw new Error(error.message);
    return data;
};
