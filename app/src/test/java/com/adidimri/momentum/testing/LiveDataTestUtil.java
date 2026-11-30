package com.adidimri.momentum.testing;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

/** Keeps a LiveData active (so its transformations run) and returns its latest value. */
public final class LiveDataTestUtil {

    private LiveDataTestUtil() {
    }

    public static <T> T observe(LiveData<T> liveData) {
        Observer<T> noOp = value -> { };
        liveData.observeForever(noOp);
        return liveData.getValue();
    }
}
