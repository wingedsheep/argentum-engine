package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RimehornAurochs = card("Rimehorn Aurochs") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Snow Creature — Aurochs"
    power = 3
    toughness = 3
    oracleText = "Trample\n" +
        "Whenever this creature attacks, it gets +1/+0 until end of turn for each other attacking Aurochs.\n" +
        "{2}{S}: Target creature blocks target creature this turn if able. ({S} can be paid with one mana from a snow source.)"

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val others = DynamicAmounts.battlefield(
            Player.Each, GameObjectFilter.Permanent.withSubtype("Aurochs").attacking(), excludeSelf = true
        ).count()
        effect = Effects.ModifyStats(others, DynamicAmounts.fixed(0), EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{2}{S}")
        val blocker = target(TargetFilter.Creature)
        val attacker = target(TargetFilter.Creature)
        effect = Effects.ForceBlock(blocker, attacker)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "118"
        artist = "Brian Despain"
        imageUri = "https://cards.scryfall.io/normal/front/3/8/3844b3f8-2d42-4265-b2dd-fa888492efff.jpg?1783943326"
        ruling("2006-07-15", "If the first creature targeted by Rimehorn Aurochs can’t block the second targeted creature (for example, because the second creature has flying and the first doesn’t, or because both creatures are controlled by the same player), the ability does nothing and the first creature is free to block whichever creature its controller chooses, or block no creatures at all.")
        ruling("2006-07-15", "Abilities of Aurochs care about other creatures that have creature type Aurochs, which includes (but is not limited to) the Ice Age card named Aurochs.")
    }
}
