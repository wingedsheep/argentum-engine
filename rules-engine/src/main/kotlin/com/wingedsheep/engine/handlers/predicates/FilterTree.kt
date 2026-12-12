package com.wingedsheep.engine.handlers.predicates

import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Each node requires its own predicates AND, when present, one complete alternative.
 * The caller supplies the same view of the candidate (live, projected or historical)
 * for every node. No flattening or copying of predicates between branches.
 */
internal fun GameObjectFilter.matchesFilterTree(matchesNode: (GameObjectFilter) -> Boolean): Boolean =
    matchesNode(this) && (anyOf.isEmpty() || anyOf.any { it.matchesFilterTree(matchesNode) })
