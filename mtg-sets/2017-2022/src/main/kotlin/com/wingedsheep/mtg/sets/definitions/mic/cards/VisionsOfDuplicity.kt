package com.wingedsheep.mtg.sets.definitions.mic.cards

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

val VisionsOfDuplicity = card("Visions of Duplicity") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Exchange control of two target creatures you don't control.\n" +
        "Flashback {8}{U}{U}. This spell costs {X} less to cast this way, where X is the greatest mana " +
        "value of a commander you own on the battlefield or in the command zone. (You may cast this card " +
        "from your graveyard for its flashback cost. Then exile it.)"

    spell {
        val (first, second) = targets(TargetFilter.CreatureOpponentControls, count = 2)
        effect = Effects.ExchangeControl(first, second)
    }

    keywordAbility(KeywordAbility.flashback("{8}{U}{U}"))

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
        collectorNumber = "33"
        artist = "Alexander Mokhov"
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f2b7a2ab-4b1b-4ab4-92b6-b6fc842fbea6.jpg?1783925371"
        ruling("2021-09-24", "A spell cast using flashback will always be exiled afterward, whether it resolves, is countered, or leaves the stack in some other way.")
        ruling("2021-09-24", "“Flashback [cost]” means “You may cast this card from your graveyard by paying [cost] rather than paying its mana cost” and “If the flashback cost was paid, exile this card instead of putting it anywhere else any time it would leave the stack.”")
        ruling("2021-09-24", "You must still follow any timing restrictions and permissions, including those based on the card's type. For instance, you can cast a sorcery using flashback only when you could normally cast a sorcery.")
        ruling("2021-09-24", "You can cast a spell using flashback even if it was somehow put into your graveyard without having been cast.")
        ruling("2021-09-24", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a flashback cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
        ruling("2021-09-24", "If a card with flashback is put into your graveyard during your turn, you can cast it if it's legal to do so before any other player can take any actions.")
    }
}
