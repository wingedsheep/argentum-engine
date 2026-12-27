package com.wingedsheep.mtg.sets.definitions.rex.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PermissionDenied = card("Permission Denied") {
    manaCost = "{W}{U}"
    colorIdentity = "UW"
    typeLine = "Instant"
    oracleText = "Counter target noncreature spell. Your opponents can't cast noncreature spells this turn."

    spell {
        target(TargetFilter.NoncreatureSpellOnStack)
        effect = Effects.CounterSpell() then Effects.CantCastSpells(
            EffectTarget.PlayerRef(Player.EachOpponent), spellFilter = GameObjectFilter.Noncreature
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "Leonardo Santanna"
        flavorText = "\"Ah, ah, ah! You didn't say the magic word.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c3e8dd5a-d52d-481d-b48c-1392462beb33.jpg?1783913634"
        ruling("2023-11-10", "If Permission Denied resolves but the spell isn't countered (perhaps because it can't be countered), opponents will still be unable to cast noncreature spells this turn.")
        ruling("2023-11-10", "Permission Denied's effect applies to all opponents, not just the player who controlled the spell targeted by Permission Denied.")
        ruling("2023-11-10", "If the spell is an illegal target as Permission Denied tries to resolve, it won't resolve and none of its effects will happen. Your opponents will still be able to cast noncreature spells this turn.")
    }
}
