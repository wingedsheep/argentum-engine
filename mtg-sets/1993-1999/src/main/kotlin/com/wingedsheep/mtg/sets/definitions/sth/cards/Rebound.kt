package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ChangedTargets
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val Rebound = card("Rebound") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Change the target of target spell that targets only a player. The new target must be a player."

    spell {
        val t = target(
            // One object for every "target", and that object is a player.
            TargetFilter.SpellOnStack.targetsOnly(GameObjectFilter.Any, includePlayers = true).targetsPlayer(Player.Any)
        )
        effect = Effects.ChangeTarget(newTargetMustBePlayer = true, spell = t, changes = ChangedTargets.ALL)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "40"
        artist = "Doug Chaffee"
        flavorText = "Insult, like an arrow, is beyond control once loosed."
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bb6ca66e-1116-4739-8375-87af99e9bba5.jpg?1783946567"
        ruling("2008-04-01", "You can’t use this on a spell unless the target spell is an Aura or uses the word “target” in its text. If it isn’t an Aura and the word “target” is not there, then the spell does not target a player at all—it just affects a player without targeting them.")
    }
}
