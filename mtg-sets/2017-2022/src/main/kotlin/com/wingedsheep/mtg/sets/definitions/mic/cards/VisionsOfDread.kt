package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.references.Player

val VisionsOfDread = card("Visions of Dread") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target opponent puts a creature card of their choice from their graveyard onto the battlefield " +
        "under your control.\n" +
        "Flashback {8}{B}{B}. This spell costs {X} less to cast this way, where X is the greatest mana " +
        "value of a commander you own on the battlefield or in the command zone. (You may cast this card " +
        "from your graveyard for its flashback cost. Then exile it.)"

    spell {
        target(Targets.Opponent)
        effect = Effects.Pipeline {
            val creatures = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.TargetOpponent, GameObjectFilter.Creature))
            val card = chooseExactly(
                1, creatures, chooser = Chooser.TargetPlayer,
                prompt = "Choose a creature card to put onto the battlefield under the spell controller's control"
            )
            move(card, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
        }
    }

    keywordAbility(KeywordAbility.flashback("{8}{B}{B}"))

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
        collectorNumber = "34"
        artist = "Andrew Mar"
        imageUri = "https://cards.scryfall.io/normal/front/2/7/2716d5b6-9ca7-4c8f-a363-1934221606a6.jpg?1783925371"
        ruling("2021-09-24", "“Flashback [cost]” means “You may cast this card from your graveyard by paying [cost] rather than paying its mana cost” and “If the flashback cost was paid, exile this card instead of putting it anywhere else any time it would leave the stack.”")
        ruling("2021-09-24", "If a card with flashback is put into your graveyard during your turn, you can cast it if it's legal to do so before any other player can take any actions.")
        ruling("2021-09-24", "If you leave the game while controlling permanents owned by other players that entered the battlefield under your control, those permanents are exiled. If the other players leave the game, they take their cards with them. (By contrast, if you leave the game while controlling permanents owned by another player you gained control of, those control-changing effects end and the permanents return to their previous controllers.)")
        ruling("2021-09-24", "You must still follow any timing restrictions and permissions, including those based on the card's type. For instance, you can cast a sorcery using flashback only when you could normally cast a sorcery.")
        ruling("2021-09-24", "The cost-reduction effect that applies if you cast Visions of Dread using flashback applies only to the generic portion of the cost to cast it, although it can apply to any additional costs there may be to cast the spell. It can't reduce any colored mana required to cast the spell.")
        ruling("2021-09-24", "You can cast a spell using flashback even if it was somehow put into your graveyard without having been cast.")
        ruling("2021-09-24", "If your commander is under the control of another player as you cast Visions of Dread using its flashback ability, that commander's mana value can be used to determine the value of X.")
        ruling("2021-09-24", "A spell cast using flashback will always be exiled afterward, whether it resolves, is countered, or leaves the stack in some other way.")
        ruling("2021-09-24", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a flashback cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
    }
}
