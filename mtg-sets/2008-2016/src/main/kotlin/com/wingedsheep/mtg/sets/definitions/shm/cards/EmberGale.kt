package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Ember Gale
 * {3}{R}
 * Sorcery
 * Creatures target player controls can't block this turn. Ember Gale deals 1 damage to each white
 * and/or blue creature that player controls.
 *
 * The can't-block is a floating group restriction (`CantBlockGroup`), so creatures that player
 * gains later in the turn can't block either (ruling); the damage hits only the white and/or blue
 * creatures there as the spell resolves.
 */
val EmberGale = card("Ember Gale") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Creatures target player controls can't block this turn. Ember Gale deals 1 damage to " +
        "each white and/or blue creature that player controls."

    spell {
        val player = target(Targets.Player)
        effect = Effects.CantBlockGroup(GroupFilter(GameObjectFilter.Creature.targetPlayerControls(player))) then
            Patterns.Group.dealDamageToAll(
                amount = 1,
                filter = GroupFilter(
                    GameObjectFilter.Creature.withAnyColor(Color.WHITE, Color.BLUE).targetPlayerControls(player)
                )
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "91"
        artist = "Steve Prescott"
        flavorText = "\"Terrible wind. It whipped sparks into our skin, then stoked them even hotter!\"\n" +
            "—Bowen, Barrenton guardcaptain"
        imageUri = "https://cards.scryfall.io/normal/front/a/c/acf0cafc-ca14-4c1a-8237-565515a81dec.jpg?1783942749"
        ruling("2008-05-01", "Ember Gale will deal damage only to white and/or blue creatures the targeted player controls at the time it resolves. However, it will prevent all creatures that player controls from blocking that turn, even if those creatures enter later.")
    }
}
