package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.scripting.ReplacementRiderTiming
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DebtOfLoyalty = card("Debt of Loyalty") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Regenerate target creature. You gain control of that creature if it regenerates this way."

    // A fresh control effect also keeps a creature borrowed until end of turn.
    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.Regenerate(
            creature,
            whenRegenerated = Effects.GiveControl(EffectTarget.TriggeringEntity, EffectTarget.Controller),
            riderTiming = ReplacementRiderTiming.WITH_REPLACEMENT
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Pete Venters"
        flavorText = "\"I killed him because I had to,\" Starke lied to Gerrard. \"But now I pledge my loyalty to you.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d19ed33b-42d4-4a5d-a763-cfb43348769c.jpg?1783946749"
        ruling("2013-07-01", "A creature with indestructible never needs to regenerate, so Debt of Loyalty will have no effect on it.")
        ruling("2008-04-01", "Casting Debt of Loyalty puts a regeneration shield on a creature. If, later in the turn, that creature would be destroyed, instead it regenerates and you gain control of it. Note that it will be tapped when you gain control of it. The control change has no duration; you’ll retain control of that creature until the game ends or until some other effect causes it to change control.")
        ruling("2008-04-01", "If you cast Debt of Loyalty but nothing happens to the targeted creature for the rest of the turn that would cause it to be destroyed, Debt of Loyalty has no visible effect. The regeneration shield wears off at the end of the turn. If the creature regenerates during a later turn, you won’t gain control of it.")
        ruling("2008-04-01", "If a creature has two regeneration shields on it — one from a Debt of Loyalty you cast and one from another effect — and it would be destroyed, its controller chooses which regeneration shield to use. If that player chooses to use the Debt of Loyalty shield, you’ll gain control of the creature. If the player chooses to use the other shield, you won’t gain control of the creature, but the Debt of Loyalty shield will remain on that creature for the rest of the turn (in case it would be destroyed again).")
        ruling("2008-04-01", "You may cast Debt of Loyalty targeting a creature you already control. If you do, and that creature would be destroyed later in the turn, it will regenerate and you’ll gain control of it (though gaining control of a creature you already control usually has no visible effect).")
    }
}
