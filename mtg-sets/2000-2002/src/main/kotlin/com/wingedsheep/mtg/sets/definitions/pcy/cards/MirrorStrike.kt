package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.RedirectScope
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MirrorStrike = card("Mirror Strike") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "All combat damage that would be dealt to you this turn by target unblocked creature is dealt to " +
        "its controller instead."

    spell {
        val t = target(TargetFilter.Creature.unblocked())
        effect = Effects.RedirectNextDamage(
            protectedTargets = listOf(EffectTarget.Controller),
            redirectTo = EffectTarget.PlayerRef(Player.ControllerOf("that creature", t)),
            scope = RedirectScope.CONTINUOUS,
            fromSource = t,
            damageType = DamageType.Combat
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "17"
        artist = "Dave Dorman"
        flavorText = "\"Enemies can be your weapons or your shields. Simply show them which they are.\"\n—*The Teachings of Zho*"
        imageUri = "https://cards.scryfall.io/normal/front/1/4/148fbe36-b22d-44e6-9341-7f707baca49d.jpg?1783945795"
    }
}
