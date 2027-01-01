package com.wingedsheep.engine.mechanics.sba

/**
 * Ordering constants for state-based action checks.
 * Lower values run first. Gaps of 100 allow easy insertion of new checks.
 */
object SbaOrder {
    const val DAY_NIGHT = 40                 // 702.145c/d/f/g (daybound/nightbound designation + transform)
    const val TRANSFORM_COPY = 44           // 712.20 ("as this transforms into …, it becomes a copy of …")
    const val TRANSFORM_ATTACH = 45         // 712.20 ("as this transforms into …, attach it to a player")
    const val DURATION_EXPIRY = 50          // 611.2b ("for as long as" durations end one-way)
    const val ATTACHED_COPY_EXPIRY = 55     // 611.2b ("becomes a copy for as long as attached")
    const val ASCEND_CITYS_BLESSING = 60    // 702.131b (ascend on a permanent is a static ability)
    const val STORIED_ENDURING_STORY = 70   // 702.195a (storied is a static ability)
    const val DEPARTED_CONTROLLER = 80      // 800.4c (control falls back to a player who has left)

    /**
     * Where the actions of CR 704 begin. The checks below this one aren't state-based actions: they
     * bring the game up to date with what is already true, so they come before the pass's one event
     * (CR 704.3) and are part of the state it starts from.
     */
    const val FIRST_ACTION = 90
    const val START_YOUR_ENGINES = FIRST_ACTION // 704.5aa (Aetherdrift speed)
    const val PLAYER_LIFE_LOSS = 100        // 704.5a
    const val EMPTY_LIBRARY_DRAW_LOSS = 120 // 704.5b (attempted draw from an empty library)
    const val COMMANDER_DAMAGE_LOSS = 150   // 704.6c (Commander format)
    const val POISON_LOSS = 200             // 704.5c
    const val GAME_LOSS_SOURCE_CHOICE = 230 // a replaced game loss whose source also dies this pass (Exquisite Archangel ruling)
    const val CONTROL_CHANGED_COMBAT = 250  // 506.4 (controller change removes from combat)
    const val STOPPED_BEING_CREATURE_COMBAT = 252 // 506.4 (an attacker/blocker stops being a creature)
    const val ATTACKED_PERMANENT_COMBAT = 255 // 506.4 (attacked planeswalker/battle leaves combat)
    const val ZERO_TOUGHNESS = 300          // 704.5f
    const val LETHAL_DAMAGE = 400           // 704.5g/h
    const val PLANESWALKER_LOYALTY = 500    // 704.5i
    const val BATTLE_DEFENSE = 550          // 704.5v/w (a battle at 0 defense)
    const val BATTLE_PROTECTOR = 560        // 704.5x/y (a battle with no legal protector)
    const val LEGEND_RULE = 600             // 704.5j
    const val WORLD_RULE = 650              // 704.5k
    const val COUNTER_ANNIHILATION = 700    // 704.5q
    const val COUNTER_LIMIT = 710           // 704.5r
    const val UNATTACHED_AURAS = 800        // 704.5m/n/p
    const val SOULBOND_UNPAIRING = 850      // 702.95e (a soulbond pair whose halves no longer qualify)
    const val SAGA_SACRIFICE = 900          // 715.4
    const val VARIANT_COMPLETION = 919
    const val DUNGEON_COMPLETION = 920      // 704.5t / 309.6 (a dungeon whose last room has resolved)
    const val SECTOR_ASSIGNMENT = 930      // 704.5u / 702.158c (space sculptor)
    const val LINKED_EXILE_LOOK_LATCH = 940 // not a CR 704 action: latches a "you may look at cards exiled with this" grant
    const val COMMANDER_ZONE_CHOICE = 950   // 903.9a (Commander format)
    const val TOKENS_IN_WRONG_ZONES = 1000  // 704.5s
    const val PHANTOM_CARD_COPIES = 1050    // 707.10a
    const val TEAM_LOSS_PROPAGATION = 8500  // 810.8a (Two-Headed Giant: a team loses together)
    const val LEAVE_GAME = 9000             // 800.4a–c (multiplayer: process a player who has left)
    const val GAME_END = 9999
}
