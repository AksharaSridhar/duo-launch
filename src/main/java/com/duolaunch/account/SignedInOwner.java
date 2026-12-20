package com.duolaunch.account;

import java.io.Serializable;

/** Who is signed in. Kept in the session, so it holds the id and nothing private. */
public record SignedInOwner(Long id) implements Serializable {
}
