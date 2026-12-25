package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val VisionsOfDominance = card("Visions of Dominance") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Put a +1/+1 counter on target creature, then double the number of +1/+1 counters on it.\n" +
        "Flashback {8}{G}{G}. This spell costs {X} less to cast this way, where X is the greatest mana " +
        "value of a commander you own on the battlefield or in the command zone. (You may cast this card " +
        "from your graveyard for its flashback cost. Then exile it.)"

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t) then
            Effects.DoubleCounters(CounterType.PLUS_ONE_PLUS_ONE, t)
    }

    keywordAbility(KeywordAbility.flashback("{8}{G}{G}"))

    val greatestCommanderValue = DynamicAmounts.max(
        DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Permanent.commander().ownedByYou()).maxManaValue(),
        DynamicAmounts.zone(Player.You, Zone.COMMAND, GameObjectFilter.Any.commander()).maxManaValue()
    )
    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(CostReductionSource.Dynamic(greatestCommanderValue)),
            castUsing = Keyword.FLASHBACK
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Andrew Mar"
        imageUri = "https://cards.scryfall.io/normal/front/1/5/15947810-9a38-417f-84dc-5a83446deb81.jpg?1783925369"
        ruling("2021-09-24", "To double the number of +1/+1 counters on a permanent, put a number of +1/+1 counters on it equal to the number it already has. Other cards that interact with putting counters on it will interact with this effect accordingly.")
        ruling("2021-09-24", "You must still follow any timing restrictions and permissions, including those based on the card's type. For instance, you can cast a sorcery using flashback only when you could normally cast a sorcery.")
        ruling("2021-09-24", "“Flashback [cost]” means “You may cast this card from your graveyard by paying [cost] rather than paying its mana cost” and “If the flashback cost was paid, exile this card instead of putting it anywhere else any time it would leave the stack.”")
        ruling("2021-09-24", "The cost-reduction effect that applies if you cast Visions of Dominance using flashback applies only to the generic portion of the cost to cast it, although it can apply to any additional costs there may be to cast the spell. It can't reduce any colored mana required to cast the spell.")
        ruling("2021-09-24", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a flashback cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
        ruling("2021-09-24", "A spell cast using flashback will always be exiled afterward, whether it resolves, is countered, or leaves the stack in some other way.")
        ruling("2021-09-24", "If a card with flashback is put into your graveyard during your turn, you can cast it if it's legal to do so before any other player can take any actions.")
        ruling("2021-09-24", "If your commander is under the control of another player as you cast Visions of Dominance using its flashback ability, that commander's mana value can be used to determine the value of X.")
        ruling("2021-09-24", "You can cast a spell using flashback even if it was somehow put into your graveyard without having been cast.")
    }
}
