package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CoerciveRecruiter = card("Coercive Recruiter") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Orc Pirate"
    power = 4
    toughness = 3
    oracleText = "Whenever this creature or another Pirate you control enters, gain control of target creature " +
        "until end of turn. Untap that creature. Until end of turn, it gains haste and becomes a Pirate in " +
        "addition to its other types."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Pirate").youControl()).enters()
        val t = target(TargetFilter.Creature)
        effect = Effects.GainControl(t, Duration.EndOfTurn) then
            Effects.Untap(t) then
            Effects.GrantKeyword(Keyword.HASTE, t) then
            Effects.AddSubtype("Pirate", t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "169"
        artist = "Randy Vargas"
        flavorText = "\"Choose, vampire: our hat on your head, or no hat, no head.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/0/20a02f1b-4f41-4285-a331-7211f4e6e2b4.jpg?1783928819"
        ruling("2020-11-10", "Coercive Recruiter's ability can target any creature, even one that's untapped or one you already control. It can even target itself or the creature that caused the ability to trigger.")
        ruling("2020-11-10", "Gaining control of a creature doesn't cause you to gain control of any Auras or Equipment attached to it.")
    }
}
