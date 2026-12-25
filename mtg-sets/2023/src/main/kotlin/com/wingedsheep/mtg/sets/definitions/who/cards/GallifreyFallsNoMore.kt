package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GallifreyFallsNoMore = card("Gallifrey Falls // No More") {
    colorIdentity = "WR"

    layout = CardLayout.SPLIT

    keywords(Keyword.FUSE)

    face("Gallifrey Falls") {
        manaCost = "{4}{R}{R}"
        typeLine = "Instant"
        oracleText = "Gallifrey Falls deals 4 damage to each creature. If a creature dealt damage this way would die this turn, exile it instead.\nFuse (You may cast one or both halves of this card from your hand.)"
        spell {
            effect = Effects.ForEachInGroup(GroupFilter.AllCreatures, Effects.MarkExileOnDeath(EffectTarget.IterationEntity) then Effects.DealDamage(4, EffectTarget.IterationEntity))
        }
    }

    face("No More") {
        manaCost = "{2}{W}"
        typeLine = "Instant"
        oracleText = "Any number of target creatures you control phase out.\nFuse (You may cast one or both halves of this card from your hand.)"
        spell {
            targets(TargetFilter.CreatureYouControl, unlimited = true)
            effect = Effects.ForEachTarget(Effects.PhaseOut(EffectTarget.ContextTarget(0)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "131"
        artist = "John Di Giovanni"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a15c30fe-fe57-4551-ace5-42e5568809b3.jpg?1783914632"
        ruling("2023-10-13", "If a player is instructed to choose a card name, the player may choose the name of either half of a split card, but not both. A split card has the chosen name if one of its two names matches the chosen name.")
        ruling("2023-10-13", "When a fused split spell resolves, follow the instructions of the left half first, then the instructions on the right half.")
        ruling("2023-10-13", "Some split cards with fuse have two monocolor halves of different colors. If such a card is cast as a fused split spell, the resulting spell is multicolored. If only one half is cast, the spell is the color of that half. While not on the stack, such a card is multicolored.")
        ruling("2023-10-13", "When resolving a fused split spell with multiple targets, treat it as you would any spell with multiple targets. If all targets are illegal when the spell tries to resolve, the spell doesn't resolve and none of its effects happen. If at least one target is still legal at that time, the spell resolves, but an illegal target can't perform any actions or have any actions performed on it.")
        ruling("2023-10-13", "If you cast a split card with fuse from your hand without paying its mana cost, you can choose to use its fuse ability and cast both halves without paying their mana costs.")
        ruling("2023-10-13", "Some split cards with fuse have two halves that are both multicolored. That card is multicolored no matter which half is cast, or if both halves are cast. It's also multicolored while not on the stack.")
        ruling("2023-10-13", "If you're casting a split card with fuse from any zone other than your hand, you can't cast both halves. You'll only be able to cast one half or the other.")
        ruling("2023-10-13", "To cast a fused split spell, pay both of its mana costs. While the spell is on the stack, its mana value is the total amount of mana in both costs.")
        ruling("2023-10-13", "On the stack, a split spell that hasn't been fused has only that half's characteristics and mana value. The other half is treated as though it didn't exist.")
        ruling("2023-10-13", "If you cast both halves of this spell fused, the targeted creatures will be dealt 4 damage first and then be phased out, even if they had less than 4 toughness. Any abilities that trigger based on those creatures being dealt damage will trigger.")
    }
}
