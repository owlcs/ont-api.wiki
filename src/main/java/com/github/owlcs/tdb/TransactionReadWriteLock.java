package com.github.owlcs.tdb;

import org.apache.jena.query.Dataset;
import org.apache.jena.query.TxnType;
import org.apache.jena.sparql.core.Transactional;
import org.apache.jena.system.Txn;
import org.apache.jena.system.TxnOp;

import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Supplier;

@SuppressWarnings("NullableProblems")
public class TransactionReadWriteLock implements ReadWriteLock {

    private final AtomicLong counter = new AtomicLong();

    private final Dataset txn;
    private final Lock readerLock;
    private final Lock writerLock;

    protected TransactionReadWriteLock(Dataset ds) {
        this(ds, new ReentrantReadWriteLock());
    }

    protected TransactionReadWriteLock(Dataset ds, ReadWriteLock lock) {
        this.txn = Objects.requireNonNull(ds);
        ReadWriteLock rwLock = Objects.requireNonNull(lock);
        this.readerLock = newTLock(TxnType.READ_COMMITTED_PROMOTE, rwLock.readLock());
        this.writerLock = newTLock(TxnType.WRITE, rwLock.writeLock());
    }

    protected TLock newTLock(TxnType type, Lock lock) {
        return new TLock(type, lock);
    }

    @Override
    public Lock readLock() {
        return readerLock;
    }

    @Override
    public Lock writeLock() {
        return writerLock;
    }

    /**
     * @see Txn#exec(Transactional, TxnType, Runnable)
     * @see Txn#calc(Transactional, TxnType, Supplier)
     */
    protected class TLock implements Lock {
        private final TxnType type;
        private final Lock lock;

        protected TLock(TxnType type, Lock lock) {
            this.type = Objects.requireNonNull(type);
            this.lock = Objects.requireNonNull(lock);
        }

        @Override
        public void lock() {
            lock.lock();
            if (counter.getAndIncrement() == 0) {
                txn.begin(type);
            } else {
                TxnOp.compatibleWithPromote(type, txn);
            }
        }

        @Override
        public void unlock() {
            if (counter.decrementAndGet() == 0) {
                if (txn.isInTransaction()) {
                    // May have been explicit commit or abort
                    txn.commit();
                }
                txn.end();
            }
            lock.unlock();
        }

        @Override
        public void lockInterruptibly() {
            throw new UnsupportedOperationException("TODO");
        }

        @Override
        public boolean tryLock() {
            throw new UnsupportedOperationException("TODO");
        }

        @Override
        public boolean tryLock(long time, TimeUnit unit) {
            throw new UnsupportedOperationException("TODO");
        }

        @Override
        public Condition newCondition() {
            throw new UnsupportedOperationException("TODO");
        }
    }
}
