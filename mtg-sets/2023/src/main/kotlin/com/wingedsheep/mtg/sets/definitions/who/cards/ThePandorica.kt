package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ThePandorica = card("The Pandorica") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Artifact"
    oracleText = "You may choose not to untap The Pandorica during your untap step.\n" +
        "{1}{W}, {T}: Untap another target nonland permanent, then it phases out. It can't phase in for as " +
        "long as The Pandorica remains tapped. When The Pandorica becomes untapped or leaves the " +
        "battlefield, that permanent phases in. Activate only as a sorcery."

    flags(AbilityFlag.MAY_NOT_UNTAP)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{W}"), Costs.Tap)
        val t = target(TargetFilter.NonlandPermanent.other())
        effect = Effects.Untap(t) then Effects.If(
            Conditions.SourceMatches(GameObjectFilter.Permanent.tapped()),
            Effects.PhaseOutUntilLeaves(t, returnsByAbility = true),
            Effects.PhaseOut(t)
        )
        timing = TimingRule.SorcerySpeed
    }

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.becomesUntapped(), Triggers.self.leaves())
        effect = Effects.PhaseInLinkedToSource()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Craig J Spearing"
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c1642e04-d39a-46dc-8157-549c225c992f.jpg?1783914681"
        ruling("2023-10-13", "Abilities that trigger when a creature becomes tapped won't trigger when a creature phases in tapped. (This might happen if the creature in question has one or more stun counters on it.)")
        ruling("2023-10-13", "Any one-shot effects that are waiting \"until [this] leaves the battlefield,\" won't happen when a permanent phases out.")
        ruling("2023-10-13", "Choices made for permanents as they entered the battlefield are remembered when they phase in.")
        ruling("2023-10-13", "Any continuous effects with a \"for as long as\" duration ignore phased-out objects. Any such effects will expire if their conditions are no longer met after ignoring the phased-out objects.")
        ruling("2023-10-13", "Each Aura and Equipment attached to a permanent that's phasing out also phases out. They will phase in with that permanent and still be attached to it. Similarly, permanents that phase out with counters phase in with those counters.")
        ruling("2023-10-13", "While a permanent is phased out, it's treated as though it doesn't exist. It can't be the target of spells or abilities, its static abilities have no effect on the game, its triggered abilities can't trigger, it can't attack or block, and so on.")
        ruling("2023-10-13", "Phasing out doesn't cause any \"leaves the battlefield\" abilities to trigger. Similarly, phasing in won't cause any \"enters the battlefield\" abilities to trigger.")
    }
}
