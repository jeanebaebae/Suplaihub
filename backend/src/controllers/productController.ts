import { type Response } from "express";
import { AuthenticatedRequest } from "../middlewares/authMiddleware.js";
import { 
    getAllCategories,
    createProduct,
    getProductBySupplier,
    updateProduct,
    deleteProduct,
    findSupplierById,
    getAllProducts
 } from "../models/productModel.js";
import { logger } from "../utils/logger.js";

export const getCategories = async (_req: AuthenticatedRequest, res: Response) => {
    try {
        const categories = await getAllCategories();
        return res.status(200).json({
            status: 'success',
            message: 'Kategori berhasil diambil',
            data: categories,
        });
    } catch (error: any) {
        logger.error('Error fetching categories', {
            error: error.message,
            stack: error.stack,
        });
        return res.status(500).json({ status: 'error', message: 'Gagal mengambil kategori' });
    }
};

export const addProduct = async (req: AuthenticatedRequest, res: Response) => {
    try {
        const userId = req.user?.userId;
        if(!userId) return res.status(401).json({ status: 'error', message: 'User tidak teridentifikasi' });

        const supplier = await findSupplierById(userId);
        if(!supplier) return res.status(404).json({ status: 'error', message: 'Supplier tidak ditemukan' });

        const { category_id, name, description, price, stock, unit } = req.body
        if(!name || price == undefined || stock == undefined) {
            return res.status(400).json({ status: 'error', message: 'Nama, harga, dan stok wajib diisi' });
        }

        const newProduct = await createProduct({
            supplier_id: supplier.id,
            category_id,
            name,
            description,
            price: Number(price),
            stock: Number(stock),
            unit,
        });

        return res.status(201).json({
            status: 'success',
            message: 'Produk berhasil ditambahkan.',
            data: newProduct,
        });
    } catch (error: any) {
        logger.error('Error in addProduct controller', {
            error: error.message,
            stack: error.stack,
        });
        return res.status(500).json({ status: 'error', message: 'Gagal menambah produk.' });
    }
}

export const getProducts = async (req: AuthenticatedRequest, res: Response) => {
    try {
        const products = await getAllProducts();
        return res.status(200).json({
            status: 'success',
            message: 'Produk berhasil diambil',
            data: products,
        });
    } catch(error: any) {
        logger.error('Error fetching all products', { error: error.message });
        return res.status(500).json({
            status: 'error',
            message: 'Failed to retrieve product data',
        });
    }
};

export const getMyProduct = async (req: AuthenticatedRequest, res: Response) => {
    try {
        const userId = req.user?.userId;
        if(!userId) return res.status(401).json({ status: 'error', message: 'User tidak teridentifikasi' });

        const supplier = await findSupplierById(userId);
        if(!supplier) return res.status(404).json({ status: 'error', message: 'Supplier tidak ditemukan' });
        
        const products = await getProductBySupplier(supplier.id);
        return res.status(200).json({
            status: 'success',
            message: 'Produk berhasil diambil',
            data: products,
        });
    } catch (error: any) {
        logger.error('Error fetching supplier products', {
            error: error.message,
            stack: error.stack,
        });
        return res.status(500).json({ status: 'error', message: 'Gagal mengambil produk' });
    }
};

export const editProduct = async (req: AuthenticatedRequest, res: Response) => {
    try {
        const userId = req.user?.userId;
        const { id } = req.params;
        if(typeof id !== 'string') return res.status(400).json({ status: 'error', message: 'ID tidak valid' });
        if(!userId) return res.status(401).json({ status: 'error', message: 'User tidak teridentifikasi' });

        const { name, description, price, stock, unit, is_active } = req.body
        const supplier = await findSupplierById(userId);
        if(!supplier) return res.status(404).json({ status: 'error', message: 'Supplier tidak ditemukan' });

        const updated = await updateProduct(id, supplier.id, req.body);
        if(!updated) {
            logger.warn('Edit product skipped: Product not found or unauthorized', { 
                id, 
                supplierId: supplier.id 
            });
            
            return res.status(404).json({ 
                status: 'error',
                message: 'Product not found or unauthorized',
            });
        }
        return res.status(200).json({
            status: 'success',
            message: 'Produk berhasil diperbarui',
            data: updated,
        });
        
    } catch (error: any) {
        logger.error('Error in editProduct controller', {
            error: error.message,
            stack: error.stack,
        });
        return res.status(500).json({ status: 'error', message: 'Gagal mengedit produk' });
    }
};

export const removeProduct = async (req: AuthenticatedRequest, res: Response) => {
    try {
        const userId = req.user?.userId;
        const { id } = req.params;
        if(typeof id !== 'string') return res.status(400).json({ status: 'error', message: 'ID tidak valid' });
        if(!userId) return res.status(401).json({ status: 'error', message: 'User tidak teridentifikasi' });

        const supplier = await findSupplierById(userId);
        if(!supplier) return res.status(404).json({ status: 'error', message: 'Supplier tidak ditemukan' });

        await deleteProduct(id, supplier.id);
        return res.status(200).json({ status: 'success', message: 'Produk berhasil dihapus' });
    } catch (error: any) {
        logger.error('Error in removeProduct controller', {
            error: error.message,
            stack: error.stack,
        });
        return res.status(500).json({ status: 'error', message: 'Gagal menghapus produk' });
    }
};




