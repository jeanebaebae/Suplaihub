import { type Response } from "express";
import fs from "fs";
import path from "path";
import crypto from "crypto";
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

const MAX_IMAGE_SIZE_BYTES = 5 * 1024 * 1024; // 5 MB
const ALLOWED_MIME_TYPES: Record<string, string> = {
    'image/jpeg': '.jpg',
    'image/jpg': '.jpg',
    'image/png': '.png',
};

export const uploadProductImage = async (req: AuthenticatedRequest, res: Response) => {
    try {
        const userId = req.user?.userId;
        if (!userId) {
            return res.status(401).json({ status: 'error', message: 'User tidak teridentifikasi' });
        }

        const supplier = await findSupplierById(userId);
        if (!supplier) {
            return res.status(404).json({ status: 'error', message: 'Supplier tidak ditemukan' });
        }

        const { image_base64, mime_type } = req.body as {
            image_base64?: string;
            mime_type?: string;
            file_name?: string;
        };

        if (!image_base64 || typeof image_base64 !== 'string') {
            return res.status(400).json({ status: 'error', message: 'Data gambar wajib diisi' });
        }

        let detectedMime = (mime_type || '').trim().toLowerCase();
        let rawBase64 = image_base64.trim();

        const dataUriMatch = rawBase64.match(/^data:(image\/(?:jpeg|jpg|png));base64,(.+)$/i);
        if (dataUriMatch) {
            detectedMime = dataUriMatch[1]!.toLowerCase();
            rawBase64 = dataUriMatch[2]!;
        }

        const ext = ALLOWED_MIME_TYPES[detectedMime];
        if (!ext) {
            return res.status(400).json({
                status: 'error',
                message: 'Format gambar tidak didukung. Gunakan JPG atau PNG.',
            });
        }

        const imageBuffer = Buffer.from(rawBase64, 'base64');
        if (imageBuffer.length === 0) {
            return res.status(400).json({ status: 'error', message: 'Data gambar tidak valid' });
        }

        if (imageBuffer.length > MAX_IMAGE_SIZE_BYTES) {
            return res.status(400).json({
                status: 'error',
                message: 'Ukuran gambar melebihi batas maksimal 5 MB',
            });
        }

        const uploadDir = path.resolve('uploads', 'products');
        fs.mkdirSync(uploadDir, { recursive: true });

        const fileName = `${crypto.randomUUID()}${ext}`;
        const filePath = path.join(uploadDir, fileName);
        fs.writeFileSync(filePath, imageBuffer);

        const imageUrl = `/uploads/products/${fileName}`;
        const fullUrl = `${req.protocol}://${req.get('host')}${imageUrl}`;

        return res.status(201).json({
            status: 'success',
            message: 'Foto produk berhasil diunggah',
            data: {
                image_url: imageUrl,
                full_url: fullUrl,
            },
        });
    } catch (error: any) {
        logger.error('Error in uploadProductImage controller', {
            error: error.message,
            stack: error.stack,
        });
        return res.status(500).json({ status: 'error', message: 'Gagal mengunggah foto produk' });
    }
};

export const addProduct = async (req: AuthenticatedRequest, res: Response) => {
    try {
        const userId = req.user?.userId;
        if(!userId) return res.status(401).json({ status: 'error', message: 'User tidak teridentifikasi' });

        const supplier = await findSupplierById(userId);
        if(!supplier) return res.status(404).json({ status: 'error', message: 'Supplier tidak ditemukan' });

        const { category_id, name, description, price, stock, unit, image_url } = req.body
        if(!name || price == undefined || stock == undefined) {
            return res.status(400).json({ status: 'error', message: 'Nama, harga, dan stok wajib diisi' });
        }

        const productPayload: {
            supplier_id: string;
            category_id?: string;
            name: string;
            description?: string;
            price: number;
            stock: number;
            unit?: string;
            image_url?: string;
        } = {
            supplier_id: supplier.id,
            category_id,
            name,
            description,
            price: Number(price),
            stock: Number(stock),
            unit,
        };

        if (typeof image_url === 'string' && image_url.trim().length > 0) {
            productPayload.image_url = image_url.trim();
        }

        const newProduct = await createProduct(productPayload);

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

        const { category_id, name, description, price, stock, unit, is_active, image_url } = req.body;
        const supplier = await findSupplierById(userId);
        if(!supplier) return res.status(404).json({ status: 'error', message: 'Supplier tidak ditemukan' });

        const updatePayload: Record<string, unknown> = {};
        if (category_id !== undefined) updatePayload.category_id = category_id;
        if (name !== undefined) updatePayload.name = name;
        if (description !== undefined) updatePayload.description = description;
        if (price !== undefined) updatePayload.price = Number(price);
        if (stock !== undefined) updatePayload.stock = Number(stock);
        if (unit !== undefined) updatePayload.unit = unit;
        if (is_active !== undefined) updatePayload.is_active = is_active;
        if (image_url !== undefined) {
            if (typeof image_url === 'string' && image_url.trim().length > 0) {
                updatePayload.image_url = image_url.trim();
            } else {
                updatePayload.image_url = null;
            }
        }

        const updated = await updateProduct(id, supplier.id, updatePayload);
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




