package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.OwnerDistribution
import com.wingedsheep.sdk.scripting.targets.TargetObject

val DesecrateReality = card("Desecrate Reality") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Instant"
    oracleText = "For each opponent, exile up to one target permanent that player controls with an even mana value. " +
        "(Zero is even.)\n" +
        "Adamant — If at least three colorless mana was spent to cast this spell, return a permanent card " +
        "with an odd mana value from your graveyard to the battlefield."

    spell {
        target = TargetObject(
            filter = TargetFilter.PermanentOpponentControls.manaValueIsEven(),
            ownerDistribution = OwnerDistribution.UP_TO_ONE,
            distributeByController = true
        )
        effect = Effects.ForEachTarget(Effects.Exile(EffectTarget.ContextTarget(0))) then Effects.If(
            Conditions.ManaSpentToCastIncludes(requiredColorless = 3),
            Effects.Pipeline {
                val cards = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.Permanent.manaValueIsOdd()))
                val card = chooseExactly(1, cards, prompt = "Return a permanent card with an odd mana value")
                move(card, CardDestination.ToZone(Zone.BATTLEFIELD))
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "714"
        artist = "Eli Minaya"
        imageUri = "https://cards.scryfall.io/normal/front/3/9/396db2cb-8fa0-436a-993d-de8bb13b848f.jpg?1783915487"
        ruling("2023-07-28", "If you copy a spell that has an adamant ability, no mana was spent to cast the copy at all, so that ability won't apply.")
        ruling("2023-07-28", "If a card has {X} in its mana cost, X is zero when it's in any zone but the stack.")
        ruling("2023-07-28", "If an effect allows you to cast a spell without paying its mana cost, you can't choose to cast it and pay unless another rule or effect allows you to cast that spell for a cost. Similarly, you can't waive a cost reduction unless that effect says you may.")
        ruling("2023-07-28", "Adamant effects check what mana was actually spent to cast a spell. If an effect allows you to spend mana \"as though it were mana\" of any color or type, that allows you to spend mana you couldn't otherwise spend, but it doesn't change what mana you spent to cast the spell.")
        ruling("2023-07-28", "Cards with no mana cost, like land cards, have a mana value of zero.")
    }
}
