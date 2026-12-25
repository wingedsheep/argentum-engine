package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TrenchBehemoth = card("Trench Behemoth") {
    manaCost = "{5}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Kraken"
    power = 7
    toughness = 7
    oracleText = "Return a land you control to its owner's hand: Untap this creature. It gains hexproof until end " +
        "of turn.\n" +
        "Landfall — Whenever a land you control enters, target creature an opponent controls attacks " +
        "during its controller's next combat phase if able."

    activatedAbility {
        cost = Costs.ReturnToHand(GameObjectFilter.Land)
        effect = Effects.Untap(EffectTarget.Self) then Effects.GrantKeyword(Keyword.HEXPROOF, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        val t = target(TargetFilter.Creature.opponentControls())
        effect = Effects.MarkMustAttackNextCombat(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "366"
        artist = "Svetlin Velinov"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/909dc123-8234-4e81-bb7b-77404d94a87c.jpg?1783928735"
        ruling("2020-11-10", "If the target creature does attack, its controller still chooses which player or planeswalker it attacks, as normal. It can attack opponents who don't control untapped Trench Behemoths waiting to crush it, if any are available.")
        ruling("2020-11-10", "You can activate Trench Behemoth's first ability even if it's already untapped and/or already has hexproof.")
        ruling("2020-11-10", "If the target creature can't attack for any reason (such as being tapped), then it doesn't attack. If there's a cost associated with having it attack, the player isn't forced to pay that cost, so it doesn't have to attack in that case either.")
        ruling("2024-11-08", "Whenever a land you control enters, each landfall ability of the permanents you control will trigger. You can put them   on the stack in any order. The last ability you put on the stack will be the first one to resolve (As a result, you can have those abilities resolve in the order of your choosing.).")
        ruling("2024-11-08", "A landfall ability doesn't trigger if a permanent already on the battlefield becomes a land.")
        ruling("2024-11-08", "A landfall ability triggers whenever a land you control enters for any reason. It triggers whenever you play a land, as well as whenever a spell or ability puts a land onto the battlefield under your control.")
    }
}
