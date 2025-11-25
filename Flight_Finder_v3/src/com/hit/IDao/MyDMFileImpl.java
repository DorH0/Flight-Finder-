package com.hit.IDao;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import com.hit.dm.DataModels;


public class MyDMFileImpl<T> implements IDao<T> {
    private final String filePath;
    private final Object fileLock = new Object();

    public MyDMFileImpl(String filePath) {
        this.filePath = filePath;
        File file = new File(filePath);
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                throw new RuntimeException("Failed to create file: " + filePath, e);
            }
        }
    }

    @Override
    public void save(T entity) {
        synchronized (fileLock) {
            List<T> dataList = loadAll();
            boolean exists = false;
            for (T existing : dataList) {
                if (existing instanceof DataModels && entity instanceof DataModels) {
                    if (((DataModels) existing).getFlightId().equals(((DataModels) entity).getFlightId())) {
                        exists = true;
                        break;
                    }
                }
            }
            if (!exists) dataList.add(entity);
            saveAll(dataList);
        }
    }

    @Override
    public void delete(T entity) {
        synchronized (fileLock) {
            List<T> dataList = loadAll();
            dataList.removeIf(e -> e.equals(entity));
            saveAll(dataList);
        }
    }

    @Override
    public T restore(String id) {
        List<T> dataList = loadAll();
        for (T entity : dataList) {
            if (entity instanceof DataModels) {
                DataModels data = (DataModels) entity;
                if (data.getFlightId().equals(id)) return entity;
            }
        }
        return null;
    }

    @Override
    public List<T> getAll() {
        return loadAll();
    }


    // Reads the file
    private List<T> loadAll() {
        File file = new File(filePath);
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = ois.readObject();
            if (obj instanceof List<?>) {
                return (List<T>) obj;
            }
            return new ArrayList<>();
        } catch (EOFException e) {
            return new ArrayList<>();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading data: " + e.getMessage());
            return new ArrayList<>();
        }
    }


    // Saves current file
    private void saveAll(List<T> dataList) {
        File originalFile = new File(filePath);

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(originalFile))) {
            oos.writeObject(dataList);
            oos.flush();
            System.out.println("Data saved successfully: " + dataList);
        } catch (IOException e) {
            System.err.println("Error saving data to file: " + filePath);
            throw new RuntimeException("Failed to save data", e);
        }
    }
}